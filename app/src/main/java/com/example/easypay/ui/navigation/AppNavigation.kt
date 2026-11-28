package com.example.easypay.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.easypay.data.network.RetrofitClient
import com.example.easypay.data.repository.AuthRepository
import com.example.easypay.data.repository.MainRepository
import com.example.easypay.ui.screens.auth.LoginScreen
import com.example.easypay.ui.screens.auth.RegisterScreen
import com.example.easypay.ui.screens.contacts.ContactsScreen
import com.example.easypay.ui.screens.history.TransactionHistoryScreen
import com.example.easypay.ui.screens.home.HomeScreen
import com.example.easypay.ui.screens.notifications.NotificationsScreen
import com.example.easypay.ui.screens.onboarding.OnboardingScreen
import com.example.easypay.ui.screens.profile.ProfileScreen
import com.example.easypay.ui.screens.transfer.RequestMoneyScreen
import com.example.easypay.ui.screens.transfer.SendMoneyScreen
import com.example.easypay.ui.viewmodels.LoginViewModel
import com.example.easypay.ui.viewmodels.MainViewModel
import com.example.easypay.ui.viewmodels.RegisterViewModel
import com.example.easypay.ui.viewmodels.TransferViewModel
import com.example.easypay.utils.ThemeMode
import com.example.easypay.utils.TokenManager

object Routes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val SEND_MONEY = "send_money?senderWalletId={senderWalletId}&recipient={recipient}"
    const val REQUEST_MONEY = "request_money?senderWalletId={senderWalletId}&recipient={recipient}"
    const val TRANSACTION_HISTORY = "transaction_history"
    const val CONTACTS = "contacts"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"

    fun createSendMoneyRoute(senderWalletId: String?, recipient: String? = null): String {
        val route = StringBuilder("send_money")
        val params = mutableListOf<String>()
        if (senderWalletId != null) params.add("senderWalletId=$senderWalletId")
        if (recipient != null) params.add("recipient=$recipient")
        if (params.isNotEmpty()) {
            route.append("?").append(params.joinToString("&"))
        }
        return route.toString()
    }

    fun createRequestMoneyRoute(senderWalletId: String?, recipient: String? = null): String {
        val route = StringBuilder("request_money")
        val params = mutableListOf<String>()
        if (senderWalletId != null) params.add("senderWalletId=$senderWalletId")
        if (recipient != null) params.add("recipient=$recipient")
        if (params.isNotEmpty()) {
            route.append("?").append(params.joinToString("&"))
        }
        return route.toString()
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {}
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val api = remember { RetrofitClient.getApi(context) }
    val authRepository = remember { AuthRepository(api, tokenManager) }
    val mainRepository = remember { MainRepository(api) }

    val startDestination = remember {
        if (!tokenManager.getAccessToken().isNullOrEmpty()) {
            Routes.HOME
        } else if (tokenManager.isFirstTimeUser()) {
            Routes.ONBOARDING
        } else {
            Routes.LOGIN
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    tokenManager.setFirstTimeUserCompleted()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return LoginViewModel(authRepository) as T
                    }
                }
            )
            LoginScreen(
                viewModel = loginViewModel,
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.REGISTER) {
            val registerViewModel: RegisterViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return RegisterViewModel(authRepository) as T
                    }
                }
            )
            RegisterScreen(
                viewModel = registerViewModel,
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) },
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            val mainViewModel: MainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return MainViewModel(mainRepository) as T
                    }
                }
            )
            HomeScreen(
                viewModel = mainViewModel,
                onNavigateToSendMoney = { senderWalletId, recipient ->
                    navController.navigate(Routes.createSendMoneyRoute(senderWalletId, recipient))
                },
                onNavigateToRequestMoney = { senderWalletId, recipient ->
                    navController.navigate(Routes.createRequestMoneyRoute(senderWalletId, recipient))
                },
                onNavigateToHistory = { navController.navigate(Routes.TRANSACTION_HISTORY) },
                onNavigateToContacts = { navController.navigate(Routes.CONTACTS) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
            )
        }
        composable(
            route = Routes.SEND_MONEY,
            arguments = listOf(
                navArgument("senderWalletId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("recipient") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val senderWalletIdArg = backStackEntry.arguments?.getString("senderWalletId")
            val recipientArg = backStackEntry.arguments?.getString("recipient") ?: ""
            val transferViewModel: TransferViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return TransferViewModel(mainRepository) as T
                    }
                }
            )
            SendMoneyScreen(
                viewModel = transferViewModel,
                initialSenderWalletId = senderWalletIdArg,
                initialRecipient = recipientArg,
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(
            route = Routes.REQUEST_MONEY,
            arguments = listOf(
                navArgument("senderWalletId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("recipient") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val recipientArg = backStackEntry.arguments?.getString("recipient") ?: ""
            val transferViewModel: TransferViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return TransferViewModel(mainRepository) as T
                    }
                }
            )
            RequestMoneyScreen(
                viewModel = transferViewModel,
                initialRequester = recipientArg,
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(Routes.TRANSACTION_HISTORY) {
            val mainViewModel: MainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return MainViewModel(mainRepository) as T
                    }
                }
            )
            TransactionHistoryScreen(
                viewModel = mainViewModel,
                onNavigateToSendMoney = { senderWalletId, recipient ->
                    navController.navigate(Routes.createSendMoneyRoute(senderWalletId, recipient))
                },
                onNavigateToRequestMoney = { senderWalletId, recipient ->
                    navController.navigate(Routes.createRequestMoneyRoute(senderWalletId, recipient))
                },
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(Routes.NOTIFICATIONS) {
            val mainViewModel: MainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return MainViewModel(mainRepository) as T
                    }
                }
            )
            NotificationsScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(Routes.CONTACTS) {
            val mainViewModel: MainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return MainViewModel(mainRepository) as T
                    }
                }
            )
            ContactsScreen(
                viewModel = mainViewModel,
                onNavigateToSendMoney = { recipient ->
                    navController.navigate(Routes.createSendMoneyRoute(null, recipient))
                },
                onNavigateToRequestMoney = { recipient ->
                    navController.navigate(Routes.createRequestMoneyRoute(null, recipient))
                },
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(Routes.PROFILE) {
            val mainViewModel: MainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return MainViewModel(mainRepository) as T
                    }
                }
            )
            ProfileScreen(
                viewModel = mainViewModel,
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                onNavigateBack = { navController.navigateUp() },
                onLogout = {
                    tokenManager.clearTokens()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}
