package com.example.academy.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    //  Helpers

    private fun <T : Any> listFlow(
        query: Query,
        cls: Class<T>,
        sorter: (List<T>) -> List<T> = { it }
    ): Flow<List<T>> = callbackFlow {
        val reg = query.addSnapshotListener { snap, err ->
            if (err != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            trySend(sorter(snap?.toObjects(cls).orEmpty()))
        }
        awaitClose { reg.remove() }
    }

    //  Auth

    private fun emailOf(username: String) = "${username.trim().lowercase()}@academy.app"

    val isSignedIn: Boolean get() = auth.currentUser != null
    val currentUid: String? get() = auth.currentUser?.uid

    fun observeAuthUid(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signUp(
        fullName: String,
        username: String,
        phone: String,
        password: String
    ): Result<Student> = runCatching {
        val u = username.trim().lowercase()
        val res = auth.createUserWithEmailAndPassword(emailOf(u), password).await()
        val uid = res.user!!.uid
        val student = Student(uid, fullName.trim(), u, phone.trim(), "student")
        db.collection("students").document(uid).set(student).await()
        student
    }

    suspend fun signIn(username: String, password: String): Result<Student> = runCatching {
        val res = auth.signInWithEmailAndPassword(emailOf(username), password).await()
        val uid = res.user!!.uid
        db.collection("students").document(uid).get().await()
            .toObject(Student::class.java) ?: error("Account data not found")
    }

    fun signOut() = auth.signOut()

    suspend fun currentStudent(): Student? {
        val uid = auth.currentUser?.uid ?: return null
        return db.collection("students").document(uid).get().await()
            .toObject(Student::class.java)
    }

    suspend fun findStudentByUsername(username: String): Student? =
        runCatching {
            db.collection("students")
                .whereEqualTo("username", username.trim().lowercase())
                .limit(1).get().await()
                .toObjects(Student::class.java).firstOrNull()
        }.getOrNull()

    //  Settings

    suspend fun payInfo(): PayInfo =
        runCatching {
            db.collection("settings").document("payment").get().await()
                .toObject(PayInfo::class.java)
        }.getOrNull() ?: PayInfo()

    //  Courses
    fun observeCourses(): Flow<List<Course>> =
        listFlow(db.collection("courses"), CourseDoc::class.java) { l -> l.sortedBy { it.id } }
            .map { docs -> if (docs.isEmpty()) sampleCourses else docs.map { it.toCourse() } }

    /** للأدمن */
    fun observeCourseDocs(): Flow<List<CourseDoc>> =
        listFlow(db.collection("courses"), CourseDoc::class.java) { l -> l.sortedBy { it.id } }
    suspend fun saveCourse(c: CourseDoc): Result<Unit> = runCatching {
        db.collection("courses").document(c.id.toString()).set(c).await()
    }

    suspend fun importSampleCourses(): Result<Unit> = runCatching {
        val batch = db.batch()
        sampleCourses.forEach { c ->
            val doc = CourseDoc(c.id, c.title, c.instructor, 0, 0, c.price, c.category)
            batch.set(db.collection("courses").document(c.id.toString()), doc)
        }
        batch.commit().await()
    }

    suspend fun deleteCourse(courseId: Int): Result<Unit> = runCatching {
        val cref = db.collection("courses").document(courseId.toString())
        val lessons = cref.collection("lessons").get().await()
        val batch = db.batch()
        lessons.documents.forEach { batch.delete(it.reference) }
        batch.delete(cref)
        batch.commit().await()
    }

    //  Lessons

    fun observeLessons(courseId: Int): Flow<List<Lesson>> =
        listFlow(
            db.collection("courses").document(courseId.toString()).collection("lessons"),
            Lesson::class.java
        ) { l -> l.sortedBy { it.order } }

    suspend fun addLesson(courseId: Int, title: String, type: String, url: String): Result<Unit> =
        runCatching {
            val cref = db.collection("courses").document(courseId.toString())
            val lref = cref.collection("lessons").document()
            val count = cref.collection("lessons").get().await().size()
            val batch = db.batch()
            batch.set(lref, Lesson(lref.id, title.trim(), count + 1, type, url.trim()))
            batch.update(cref, if (type == "PDF") "pdfs" else "lessons", FieldValue.increment(1))
            batch.commit().await()
        }

    suspend fun deleteLesson(courseId: Int, lesson: Lesson): Result<Unit> = runCatching {
        val cref = db.collection("courses").document(courseId.toString())
        val batch = db.batch()
        batch.delete(cref.collection("lessons").document(lesson.id))
        batch.update(cref, if (lesson.type == "PDF") "pdfs" else "lessons", FieldValue.increment(-1))
        batch.commit().await()
    }

    //  Payments

    /** رقم الدور بيبدأ من 1 كل يوم. */
    private suspend fun nextQueueNumber(): Int {
        val day = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val ref = db.collection("counters").document("queue-$day")
        return db.runTransaction { tx ->
            val snap = tx.get(ref)
            val next = (snap.getLong("value") ?: 0L) + 1L
            tx.set(ref, mapOf("value" to next))
            next.toInt()
        }.await()
    }

    /** لو الطالب عنده طلب PENDING أو APPROVED لنفس الكورس بنرجّعه بدل ما نعمل طلب جديد. */
    suspend fun createPayment(student: Student, course: Course, method: String): Result<Payment> =
        runCatching {
            val existing = db.collection("payments")
                .whereEqualTo("studentId", student.id)
                .get().await()
                .toObjects(Payment::class.java)
                .firstOrNull {
                    it.courseId == course.id &&
                            (it.status == "PENDING" || it.status == "APPROVED")
                }
            if (existing != null) return@runCatching existing

            val doc = db.collection("payments").document()
            val queue = if (method == "Cash at Center") nextQueueNumber() else 0
            val p = Payment(
                id = doc.id,
                studentId = student.id,
                studentName = student.fullName,
                courseId = course.id,
                courseTitle = course.title,
                amount = course.price,
                method = method,
                status = "PENDING",
                queueNumber = queue,
                createdAt = System.currentTimeMillis()
            )
            doc.set(p).await()
            p
        }
    suspend fun submitReference(paymentId: String, reference: String): Result<Unit> =
        runCatching {
            db.collection("payments").document(paymentId)
                .update("reference", reference).await()
        }

    /** الموافقة بتفتح الكورس (enrollment)، والرفض/السحب بيقفله. */
    suspend fun setPaymentStatus(p: Payment, status: PaymentStatus): Result<Unit> =
        runCatching {
            val batch = db.batch()
            batch.update(db.collection("payments").document(p.id), "status", status.name)
            val enr = db.collection("enrollments").document("${p.studentId}_${p.courseId}")
            if (status == PaymentStatus.APPROVED) {
                batch.set(
                    enr,
                    mapOf("studentId" to p.studentId, "courseId" to p.courseId, "paymentId" to p.id)
                )
            } else {
                batch.delete(enr)
            }
            batch.commit().await()
        }

    fun observePayment(id: String): Flow<Payment?> = callbackFlow {
        val reg = db.collection("payments").document(id)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snap?.toObject(Payment::class.java))
            }
        awaitClose { reg.remove() }
    }

    fun observeMyPayments(studentId: String): Flow<List<Payment>> =
        listFlow(
            db.collection("payments").whereEqualTo("studentId", studentId),
            Payment::class.java
        ) { l -> l.sortedByDescending { it.createdAt } }

    fun observeAllPayments(): Flow<List<Payment>> =
        listFlow(db.collection("payments"), Payment::class.java) { l ->
            l.sortedByDescending { it.createdAt }
        }

    //  Grades

    fun observeMyGrades(studentId: String): Flow<List<Grade>> =
        listFlow(
            db.collection("grades").whereEqualTo("studentId", studentId),
            Grade::class.java
        ) { l -> l.sortedByDescending { it.createdAt } }

    fun observeAllGrades(): Flow<List<Grade>> =
        listFlow(db.collection("grades"), Grade::class.java) { l ->
            l.sortedByDescending { it.createdAt }
        }

    suspend fun addGrade(g: Grade): Result<Unit> = runCatching {
        val doc = db.collection("grades").document()
        doc.set(g.copy(id = doc.id, createdAt = System.currentTimeMillis())).await()
    }

    suspend fun deleteGrade(id: String): Result<Unit> = runCatching {
        db.collection("grades").document(id).delete().await()
    }
}