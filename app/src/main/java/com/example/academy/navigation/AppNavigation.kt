package com.example.academy.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.academy.data.AppRepository
import com.example.academy.data.Course
import com.example.academy.data.CourseDoc
import com.example.academy.data.Grade
import com.example.academy.data.Lesson
import com.example.academy.data.PayInfo
import com.example.academy.data.Payment
import com.example.academy.data.PaymentStatus
import com.example.academy.data.Student
import com.example.academy.data.sampleCourses
import com.example.academy.ui.screens.AdminCoursesScreen
import com.example.academy.ui.screens.AdminGradesScreen
import com.example.academy.ui.screens.AdminLessonsScreen
import com.example.academy.ui.screens.AdminScreen
import com.example.academy.ui.screens.CourseContentScreen
import com.example.academy.ui.screens.CourseDetailsScreen
import com.example.academy.ui.screens.ForgotPasswordScreen
import com.example.academy.ui.screens.GradesScreen
import com.example.academy.ui.screens.HomeScreen
import com.example.academy.ui.screens.MyLearningScreen
import com.example.academy.ui.screens.PdfViewerScreen
import com.example.academy.ui.screens.ProfileScreen
import com.example.academy.ui.screens.SignInScreen
import com.example.academy.ui.screens.SignUpScreen
import com.example.academy.ui.screens.SplashScreen
import com.example.academy.ui.screens.VideoPlayerScreen
import com.example.academy.ui.screens.Payment.CheckoutScreen
import com.example.academy.ui.screens.Payment.PaymentStatusScreen
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val SIGN_IN = "sign_in"
    const val SIGN_UP = "sign_up"
    const val FORGOT = "forgot"
    const val GATE = "gate"

    // الطالب
    const val HOME = "home"
    const val PROFILE = "profile"
    const val GRADES = "grades"
    const val MY_LEARNING = "my_learning"
    const val COURSE = "course/{courseId}"
    const val CHECKOUT = "checkout/{courseId}"
    const val PAYMENT = "payment/{paymentId}"
    const val CONTENT = "content/{courseId}"
    const val VIDEO = "video"
    const val PDF = "pdf"

    // الأدمن
    const val ADMIN = "admin"
    const val ADMIN_COURSES = "admin_courses"
    const val ADMIN_LESSONS = "admin_lessons/{courseId}"
    const val ADMIN_GRADES = "admin_grades"

    fun courseRoute(id: Int) = "course/$id"
    fun checkoutRoute(id: Int) = "checkout/$id"
    fun paymentRoute(id: String) = "payment/$id"
    fun contentRoute(id: Int) = "content/$id"
    fun adminLessonsRoute(id: Int) = "admin_lessons/$id"
}

private fun NavHostController.signOutToSignIn() {
    AppRepository.signOut()
    navigate(Routes.SIGN_IN) { popUpTo(0) { inclusive = true } }
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    //  مشتركة بين الشاشات
    val uid by produceState<String?>(AppRepository.currentUid) {AppRepository.observeAuthUid().collect { value = it }
    }
    val student by produceState<Student?>(null, uid) {
        val u = uid
        value = if (u == null) null else runCatching { AppRepository.currentStudent() }.getOrNull()
    }
    val courses by produceState(sampleCourses, uid) {
        val u = uid
        if (u == null) value = sampleCourses
        else AppRepository.observeCourses().collect { value = it }
    }
    val myPayments by produceState(emptyList<Payment>(), uid) {
        val u = uid
        if (u == null) value = emptyList()
        else AppRepository.observeMyPayments(u).collect { value = it }
    }

    // الدرس المفتوح حاليًا (فيديو أو PDF)
    var openLesson by remember { mutableStateOf<Lesson?>(null) }

    fun courseOf(id: Int?): Course =
        courses.find { it.id == id } ?: courses.firstOrNull() ?: sampleCourses.first()

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_LONG).show()

    //  التنقل بين تبويبات الطالب والأدمن
    fun studentTab(current: String): (String) -> Unit = { tab ->
        if (tab != current) {
            when (tab) {
                "Home" -> nav.popBackStack(Routes.HOME, false)
                else -> {
                    val route = when (tab) {
                        "Profile" -> Routes.PROFILE
                        "Grades" -> Routes.GRADES
                        else -> Routes.MY_LEARNING
                    }
                    nav.navigate(route) {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    fun adminTab(current: String): (String) -> Unit = { tab ->
        if (tab != current) {
            when (tab) {
                "Payments" -> nav.popBackStack(Routes.ADMIN, false)
                else -> {
                    val route = if (tab == "Courses") Routes.ADMIN_COURSES else Routes.ADMIN_GRADES
                    nav.navigate(route) {
                        popUpTo(Routes.ADMIN)
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {

        //  Splash + Auth
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    val target = if (AppRepository.isSignedIn) Routes.GATE else Routes.SIGN_IN
                    nav.navigate(target) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            )
        }

        composable(Routes.SIGN_IN) {
            SignInScreen(
                onSignInClick = {
                    nav.navigate(Routes.GATE) { popUpTo(Routes.SIGN_IN) { inclusive = true } }
                },
                onSignUpClick = { nav.navigate(Routes.SIGN_UP) },
                onForgotClick = { nav.navigate(Routes.FORGOT) }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onBackToSignIn = { nav.popBackStack() },
                onCreated = { nav.popBackStack() }
            )
        }

        composable(Routes.FORGOT) {
            ForgotPasswordScreen(onBackToSignIn = { nav.popBackStack() })
        }

        // يقرر أدمن ولا طالب
        composable(Routes.GATE) {
            LaunchedEffect(Unit) {
                val s = runCatching { AppRepository.currentStudent() }.getOrNull()
                when {
                    s == null -> {
                        toast("Could not load your account")
                        nav.signOutToSignIn()
                    }
                    s.isAdmin -> nav.navigate(Routes.ADMIN) {
                        popUpTo(Routes.GATE) { inclusive = true }
                    }
                    else -> nav.navigate(Routes.HOME) {
                        popUpTo(Routes.GATE) { inclusive = true }
                    }
                }
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        //  الطالب: التبويبات
        composable(Routes.HOME) {
            HomeScreen(
                studentName = student?.fullName.orEmpty(),
                courses = courses,
                payments = myPayments,
                onCourseClick = { id -> nav.navigate(Routes.courseRoute(id)) },
                onPaymentClick = { paymentId ->
                    val p = myPayments.find { it.id == paymentId }
                    if (p != null && p.status == "APPROVED") {
                        nav.navigate(Routes.contentRoute(p.courseId))
                    } else {
                        nav.navigate(Routes.paymentRoute(paymentId))
                    }
                },
                onNavigate = studentTab("Home")
            )
        }

        composable(Routes.MY_LEARNING) {
            val activeIds = myPayments.filter { it.status == "APPROVED" }.map { it.courseId }.toSet()
            MyLearningScreen(
                courses = courses.filter { it.id in activeIds },
                onOpen = { id -> nav.navigate(Routes.contentRoute(id)) },
                onNavigate = studentTab("My Learning")
            )
        }

        composable(Routes.GRADES) {
            val grades by produceState(emptyList<Grade>(), uid) {
                val u = uid
                if (u != null) AppRepository.observeMyGrades(u).collect { value = it }
            }
            GradesScreen(grades = grades, onNavigate = studentTab("Grades"))
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                student = student,
                onNavigate = studentTab("Profile"),
                onSignOut = { nav.signOutToSignIn() }
            )
        }

        //  الطالب: الكورس والدفع
        composable(
            Routes.COURSE,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { entry ->
            val course = courseOf(entry.arguments?.getInt("courseId"))
            CourseDetailsScreen(
                title = course.title,
                instructor = course.instructor,
                price = course.price,
                lessons = course.lessons,
                pdfs = course.pdfs,
                onBack = { nav.popBackStack() },
                onEnroll = {
                    val approved = myPayments.firstOrNull {
                        it.courseId == course.id && it.status == "APPROVED"
                    }
                    val pending = myPayments.firstOrNull {
                        it.courseId == course.id && it.status == "PENDING"
                    }
                    when {
                        approved != null -> nav.navigate(Routes.contentRoute(course.id))
                        pending != null -> nav.navigate(Routes.paymentRoute(pending.id))
                        else -> nav.navigate(Routes.checkoutRoute(course.id))
                    }
                }
            )
        }

        composable(
            Routes.CHECKOUT,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { entry ->
            val course = courseOf(entry.arguments?.getInt("courseId"))
            var busy by remember { mutableStateOf(false) }

            CheckoutScreen(
                title = course.title,
                instructor = course.instructor,
                lessons = course.lessons,
                pdfs = course.pdfs,price = course.price,
                onBack = { nav.popBackStack() },
                onContinue = { method ->
                    if (!busy) {
                        busy = true
                        scope.launch {
                            val s = runCatching { AppRepository.currentStudent() }.getOrNull()
                            if (s == null) {
                                busy = false
                                toast("Please sign in again")
                                return@launch
                            }
                            AppRepository.createPayment(s, course, method).fold(
                                onSuccess = {
                                    busy = false
                                    nav.navigate(Routes.paymentRoute(it.id)) {
                                        popUpTo(Routes.HOME)
                                    }
                                },
                                onFailure = {
                                    busy = false
                                    toast(it.message ?: "Could not create the request")
                                }
                            )
                        }
                    }
                }
            )
        }

        composable(
            Routes.PAYMENT,
            arguments = listOf(navArgument("paymentId") { type = NavType.StringType })
        ) { entry ->
            val paymentId = entry.arguments?.getString("paymentId").orEmpty()
            val payment by produceState<Payment?>(null, paymentId) {
                AppRepository.observePayment(paymentId).collect { value = it }
            }
            val payInfo by produceState(PayInfo()) {
                value = AppRepository.payInfo()
            }

            val p = payment
            if (p == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                PaymentStatusScreen(
                    payment = p,
                    instructor = courseOf(p.courseId).instructor,
                    studentCode = "STU-" + p.studentId.take(6).uppercase(),
                    payInfo = payInfo,
                    onBack = { nav.popBackStack() },
                    onSubmitReference = { ref ->
                        scope.launch {
                            AppRepository.submitReference(p.id, ref).fold(
                                onSuccess = { toast("Reference submitted") },
                                onFailure = { toast(it.message ?: "Could not submit") }
                            )
                        }
                    },
                    onGoToLearning = {
                        nav.navigate(Routes.MY_LEARNING) {
                            popUpTo(Routes.HOME)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        //  الطالب: محتوى الكورس
        composable(
            Routes.CONTENT,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("courseId") ?: 0
            val lessons by produceState(emptyList<Lesson>(), id) {
                AppRepository.observeLessons(id).collect { value = it }
            }
            CourseContentScreen(
                course = courseOf(id),
                lessons = lessons,
                onBack = { nav.popBackStack() },
                onOpenLesson = { l ->
                    openLesson = l
                    nav.navigate(if (l.type == "PDF") Routes.PDF else Routes.VIDEO)
                }
            )
        }
        composable(Routes.VIDEO) {
            val l = openLesson
            if (l == null) {
                LaunchedEffect(Unit) { nav.popBackStack() }
            } else {
                VideoPlayerScreen(title = l.title, url = l.url, onBack = { nav.popBackStack() })
            }
        }

        composable(Routes.PDF) {
            val l = openLesson
            if (l == null) {
                LaunchedEffect(Unit) { nav.popBackStack() }
            } else {
                PdfViewerScreen(title = l.title, url = l.url, onBack = { nav.popBackStack() })
            }
        }

        //  الأدمن
        composable(Routes.ADMIN) {
            val payments by produceState(emptyList<Payment>()) {
                AppRepository.observeAllPayments().collect { value = it }
            }
            fun setStatus(p: Payment, status: PaymentStatus) {
                scope.launch {
                    AppRepository.setPaymentStatus(p, status)
                        .onFailure { toast(it.message ?: "Could not update") }
                }
            }
            AdminScreen(
                adminName = student?.fullName ?: "Admin",
                payments = payments,
                onApprove = { setStatus(it, PaymentStatus.APPROVED) },
                onReject = { setStatus(it, PaymentStatus.REJECTED) },
                onSignOut = { nav.signOutToSignIn() },
                onNavigate = adminTab("Payments")
            )
        }

        composable(Routes.ADMIN_COURSES) {
            val docs by produceState(emptyList<CourseDoc>()) {
                AppRepository.observeCourseDocs().collect { value = it }
            }
            AdminCoursesScreen(
                courses = docs,
                onSave = { c ->
                    scope.launch {
                        AppRepository.saveCourse(c).onFailure { toast(it.message ?: "Could not save") }
                    }
                },
                onManage = { id -> nav.navigate(Routes.adminLessonsRoute(id)) },
                onDelete = { id ->
                    scope.launch {
                        AppRepository.deleteCourse(id).onFailure { toast(it.message ?: "Could not delete") }
                    }
                },
                onImportSamples = {
                    scope.launch {
                        AppRepository.importSampleCourses()
                            .onFailure { toast(it.message ?: "Could not import") }
                    }
                },
                onNavigate = adminTab("Courses"),
                onSignOut = { nav.signOutToSignIn() }
            )
        }

        composable(
            Routes.ADMIN_LESSONS,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("courseId") ?: 0
            val docs by produceState(emptyList<CourseDoc>()) {
                AppRepository.observeCourseDocs().collect { value = it }
            }
            val lessons by produceState(emptyList<Lesson>(), id) {
                AppRepository.observeLessons(id).collect { value = it }
            }
            AdminLessonsScreen(
                courseTitle = docs.find { it.id == id }?.title ?: "Course",
                lessons = lessons,
                onAdd = { title, type, url ->
                    scope.launch {
                        AppRepository.addLesson(id, title, type, url)
                            .onFailure { toast(it.message ?: "Could not add") }
                    }
                },
                onDelete = { l ->
                    scope.launch {
                        AppRepository.deleteLesson(id, l)
                            .onFailure { toast(it.message ?: "Could not delete") }
                    }
                },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.ADMIN_GRADES) {
            val grades by produceState(emptyList<Grade>()) {
                AppRepository.observeAllGrades().collect { value = it }
            }
            AdminGradesScreen(
                courses = courses,
                grades = grades,
                findStudent = { username -> AppRepository.findStudentByUsername(username) },
                onSave = { g ->
                    scope.launch {
                        AppRepository.addGrade(g)
                            .onSuccess { toast("Grade saved") }
                            .onFailure { toast(it.message ?: "Could not save") }
                    }
                },
                onDelete = { g ->
                    scope.launch {
                        AppRepository.deleteGrade(g.id)
                            .onFailure { toast(it.message ?: "Could not delete") }
                    }
                },
                onNavigate = adminTab("Grades"),
                onSignOut = { nav.signOutToSignIn() }
            )
        }
    }
}