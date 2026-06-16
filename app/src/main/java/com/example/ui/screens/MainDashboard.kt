package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import com.example.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PropertyViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(viewModel: PropertyViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val properties by viewModel.propertiesForUser.collectAsStateWithLifecycle()
    val complaints by viewModel.complaintsForUser.collectAsStateWithLifecycle()
    val payments by viewModel.paymentsForUser.collectAsStateWithLifecycle()
    val guests by viewModel.guestsForUser.collectAsStateWithLifecycle()
    val notices by viewModel.noticesForUser.collectAsStateWithLifecycle()
    
    // We also read standard lists for the dropdowns
    val allPropertiesRaw by viewModel.allProperties.collectAsStateWithLifecycle()
    
    var showRegisterDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Business,
                                contentDescription = "PropEase Logo",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "PropEase",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                letterSpacing = (-0.2).sp
                            )
                            currentUser?.let { user ->
                                Text(
                                    text = when (user.role) {
                                        "LANDLORD" -> "Owner: ${user.name}"
                                        "AGENT" -> "Agent: ${user.name}"
                                        else -> "Tenant: ${user.name}"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                },
                actions = {
                    var isThemeMenuExpanded by remember { mutableStateOf(false) }
                    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
                    
                    Box {
                        IconButton(
                            onClick = { isThemeMenuExpanded = true },
                            modifier = Modifier
                                .testTag("theme_toggle_button")
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = when (themeMode) {
                                    "LIGHT" -> Icons.Filled.LightMode
                                    "DARK" -> Icons.Filled.DarkMode
                                    else -> Icons.Filled.Contrast
                                },
                                contentDescription = "Change Color Theme",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        DropdownMenu(
                            expanded = isThemeMenuExpanded,
                            onDismissRequest = { isThemeMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Light Theme") },
                                onClick = {
                                    viewModel.setThemeMode("LIGHT")
                                    isThemeMenuExpanded = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.LightMode, null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.testTag("theme_btn_light")
                            )
                            DropdownMenuItem(
                                text = { Text("Dark Theme") },
                                onClick = {
                                    viewModel.setThemeMode("DARK")
                                    isThemeMenuExpanded = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.DarkMode, null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.testTag("theme_btn_dark")
                            )
                            DropdownMenuItem(
                                text = { Text("System Default") },
                                onClick = {
                                    viewModel.setThemeMode("SYSTEM")
                                    isThemeMenuExpanded = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Contrast, null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.testTag("theme_btn_system")
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))

                    currentUser?.let { user ->
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier
                                .testTag("logout_button")
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ExitToApp,
                                contentDescription = "Log Out",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            val barUser = currentUser
            if (barUser != null) {
                PropEaseBottomNavBar(
                    role = barUser.role,
                    currentTab = currentTab,
                    onTabSelected = { viewModel.setTab(it) }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val activeUser = currentUser
            if (activeUser == null) {
                var pendingApprovalUser by remember { mutableStateOf<User?>(null) }
                if (pendingApprovalUser != null) {
                    AlertDialog(
                        onDismissRequest = { pendingApprovalUser = null },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.error)
                                Text("Profile Locked: Verification Pending", fontWeight = FontWeight.Bold)
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("The account associated with ${pendingApprovalUser!!.name} (${pendingApprovalUser!!.role}) is currently pending approval.", fontSize = 13.sp)
                                Text("Verification details and dossier links were compiled and transmitted to tosindf@gmail.com for security audit. Please log in as the 'Super Admin' to instantly accept and activate this profile on your system control.", fontSize = 12.sp, color = Color.Gray)
                            }
                        },
                        confirmButton = {
                            Button(onClick = { pendingApprovalUser = null }) {
                                Text("Dismiss")
                            }
                        }
                    )
                }

                LoginScreen(
                    users = users,
                    onUserSelected = { u ->
                        if (!u.isApproved && u.role != "SUPER_ADMIN") {
                            pendingApprovalUser = u
                        } else {
                            viewModel.login(u)
                        }
                    },
                    onRegisterClick = { showRegisterDialog = true },
                    viewModel = viewModel
                )
            } else {
                // Main Multi-Role Switchboard
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                    },
                    label = "TabTransition"
                ) { targetTab ->
                    when (activeUser.role) {
                        "TENANT" -> TenantDashboard(
                            tab = targetTab,
                            viewModel = viewModel,
                            properties = properties,
                            complaints = complaints,
                            payments = payments,
                            notices = notices,
                            guests = guests
                        )
                        "AGENT" -> AgentDashboard(
                            tab = targetTab,
                            viewModel = viewModel,
                            allUsers = users,
                            properties = properties,
                            complaints = complaints,
                            payments = payments,
                            notices = notices
                        )
                        "LANDLORD" -> LandlordDashboard(
                            tab = targetTab,
                            viewModel = viewModel,
                            properties = properties,
                            complaints = complaints,
                            payments = payments,
                            notices = notices
                        )
                        "SUPER_ADMIN" -> SuperAdminDashboard(
                            tab = targetTab,
                            viewModel = viewModel,
                            allUsers = users,
                            properties = properties,
                            complaints = complaints,
                            payments = payments
                        )
                    }
                }
            }
        }
    }

    if (showRegisterDialog) {
        RegisterUserDialog(
            onDismiss = { showRegisterDialog = false },
            onRegister = { name, email, role, phone, username, password ->
                viewModel.registerNewUser(name, email, role, phone, username, password)
            }
        )
    }
}

// --------------------------------------------------------------------------------------------------
// SYSTEM BAR NAVIGATION
// --------------------------------------------------------------------------------------------------
@Composable
fun PropEaseBottomNavBar(
    role: String,
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        val menuItems = when (role) {
            "TENANT" -> listOf(
                Triple("home", "Home", Icons.Filled.Home),
                Triple("complaints", "Complaints", Icons.Filled.Build),
                Triple("guests", "Visitors", Icons.Filled.VpnKey),
                Triple("chat", "Chat", Icons.Filled.Chat)
            )
            "AGENT" -> listOf(
                Triple("home", "Portfolio", Icons.Filled.Business),
                Triple("complaints", "Maintenance", Icons.Filled.Engineering),
                Triple("payments", "Finances", Icons.Filled.AccountBalanceWallet),
                Triple("chat", "Tenant Chat", Icons.Filled.Comment)
            )
            "SUPER_ADMIN" -> listOf(
                Triple("home", "Approvals", Icons.Filled.Campaign),
                Triple("users", "Accounts", Icons.Filled.Group),
                Triple("properties", "Properties", Icons.Filled.HomeWork)
            )
            else -> listOf( // "LANDLORD"
                Triple("home", "Properties", Icons.Filled.Landscape),
                Triple("finance", "Revenue Reports", Icons.Filled.DonutLarge),
                Triple("notices", "Agent Alerts", Icons.Filled.Campaign)
            )
        }

        menuItems.forEach { (route, label, tabIcon) ->
            NavigationBarItem(
                selected = currentTab == route || (route == "home" && currentTab == ""),
                onClick = { onTabSelected(route) },
                icon = { Icon(imageVector = tabIcon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.tertiary,
                    selectedTextColor = MaterialTheme.colorScheme.tertiary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                ),
                modifier = Modifier.testTag("nav_tab_$route")
            )
        }
    }
}

// --------------------------------------------------------------------------------------------------
// SIGN IN / ACCOUNT MANAGER LAYOUT (WHITE AND CARBON THEME)
// --------------------------------------------------------------------------------------------------
@Composable
fun LoginScreen(
    users: List<User>,
    onUserSelected: (User) -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: PropertyViewModel
) {
    var selectedRole by remember { mutableStateOf("TENANT") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    
    var usernameState by remember { mutableStateOf("") }
    var passwordState by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Transparent Watermarked Logo Background Layer
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.propease_logo_1781080490079),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .graphicsLayer(alpha = 0.05f)
            )
        }

        // Top-Right Dropdown Selector for selecting Role explicitly
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(16.dp)
        ) {
            Button(
                onClick = { dropdownExpanded = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E1E24),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("role_dropdown_trigger")
            ) {
                Icon(
                    imageVector = Icons.Filled.FilterList,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when (selectedRole) {
                        "TENANT" -> "Tenant Port"
                        "AGENT" -> "Agent Port"
                        "LANDLORD" -> "Landlord Port"
                        "SUPER_ADMIN" -> "Super Admin"
                        else -> "Sign In Role"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                listOf(
                    "TENANT" to "Tenant occupant",
                    "AGENT" to "Portfolio Agent",
                    "LANDLORD" to "Asset Investor",
                    "SUPER_ADMIN" to "Super Admin Dashboard"
                ).forEach { (role, label) ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(role, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E1E24))
                                Text(label, fontSize = 10.sp, color = Color.Gray)
                            }
                        },
                        onClick = {
                            selectedRole = role
                            dropdownExpanded = false
                            loginError = null
                            usernameState = ""
                            passwordState = ""
                        },
                        modifier = Modifier.testTag("role_select_$role")
                    )
                }
            }
        }

        // Foreground Content
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            item {
                Spacer(modifier = Modifier.height(48.dp))
                
                // Elegant Header Badge
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1E1E24)), // Carbon Background
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.HomeWork,
                        contentDescription = "PropEase Logo Icon",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "PROPEASE",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    color = Color(0xFF1E1E24) // Carbon Dark Display text
                )
                
                Text(
                    text = "Enterprise Facility Ledger & Leasehold Control Hub",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))
            }

            // Quick Portal Selection Options
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SELECT PORTAL OR DASHBOARD ACCESS PORT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val ports = listOf(
                            Triple("TENANT", "Tenant Port", Icons.Filled.Person),
                            Triple("AGENT", "Agent Port", Icons.Filled.SupportAgent),
                            Triple("LANDLORD", "Landlord Port", Icons.Filled.RealEstateAgent)
                        )
                        ports.forEach { (role, title, icon) ->
                            val isSelected = selectedRole == role
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedRole = role
                                        loginError = null
                                        usernameState = ""
                                        passwordState = ""
                                    }
                                    .testTag("portal_option_${role}"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF1E1E24) else Color(0xFFF1F5F9)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFF1E1E24) else Color.LightGray.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = title,
                                        tint = if (isSelected) Color.White else Color(0xFF1E1E24),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color(0xFF1E1E24),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val adminUser = users.firstOrNull { it.role == "SUPER_ADMIN" }
                                if (adminUser != null) {
                                    onUserSelected(adminUser)
                                } else {
                                    viewModel.login(
                                        User(
                                            id = 1,
                                            name = "Super Admin",
                                            role = "SUPER_ADMIN",
                                            email = "admin@propease.com",
                                            phoneNumber = "000-000-0000",
                                            username = "admin",
                                            password = "password",
                                            isApproved = true
                                        )
                                    )
                                }
                            }
                            .testTag("super_admin_bypass_button"),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("🛡️ ACCESS SUPER ADMIN CONSOLE DIRECTLY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Centralized Login Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBFD)),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Log In as ${selectedRole.replace("_", " ")}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF1E1E24)
                        )
                        
                        if (loginError != null) {
                            Text(
                                text = loginError!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = usernameState,
                            onValueChange = {
                                usernameState = it
                                loginError = null
                            },
                            label = { Text("Username") },
                            leadingIcon = {
                                Icon(Icons.Filled.Person, null, tint = Color.Gray)
                            },
                            modifier = Modifier.fillMaxWidth().testTag("login_username_field"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = passwordState,
                            onValueChange = {
                                passwordState = it
                                loginError = null
                            },
                            label = { Text("Password") },
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, null, tint = Color.Gray)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color.Gray
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().testTag("login_password_field"),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (usernameState.isBlank() || passwordState.isBlank()) {
                                    loginError = "Please enter both username and password."
                                } else {
                                    val matchedUser = users.firstOrNull {
                                        it.role == selectedRole &&
                                        it.username.equals(usernameState.trim(), ignoreCase = true) &&
                                        it.password == passwordState
                                    }
                                    if (matchedUser != null) {
                                        onUserSelected(matchedUser)
                                    } else {
                                        loginError = "Invalid username or password for ${selectedRole.replace("_", " ")}."
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button")
                        ) {
                            Icon(Icons.Filled.Login, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Secure Portal Sign In", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Match Registered Directory under current Selected Role as clickable shortcuts
            val matchingUsers = users.filter { it.role == selectedRole }
            if (matchingUsers.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "REGISTERED ${selectedRole} DEMO ACCOUNTS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        matchingUsers.forEach { user ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .clickable {
                                        usernameState = user.username
                                        passwordState = user.password
                                        loginError = null
                                    }
                                    .testTag("user_profile_${user.name.replace(" ", "_")}"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when (user.role) {
                                                        "AGENT" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                        "LANDLORD" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                                        "SUPER_ADMIN" -> Color(0xFF1E1E24).copy(alpha = 0.15f)
                                                        else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (user.role) {
                                                    "AGENT" -> Icons.Filled.SupportAgent
                                                    "LANDLORD" -> Icons.Filled.RealEstateAgent
                                                    "SUPER_ADMIN" -> Icons.Filled.AdminPanelSettings
                                                    else -> Icons.Filled.Person
                                                },
                                                contentDescription = null,
                                                tint = when (user.role) {
                                                    "AGENT" -> MaterialTheme.colorScheme.primary
                                                    "LANDLORD" -> MaterialTheme.colorScheme.secondary
                                                    "SUPER_ADMIN" -> Color(0xFF1E1E24)
                                                    else -> MaterialTheme.colorScheme.tertiary
                                                },
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E1E24))
                                            Text("Username: ${user.username} | Pass: ${user.password}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconButton(
                                            onClick = {
                                                // Fast direct sign-in!
                                                onUserSelected(user)
                                            },
                                            modifier = Modifier.size(32.dp).testTag("direct_signin_${user.username}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ExitToApp,
                                                contentDescription = "Fast Login",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // New Partner Registration CTA
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                    border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "New Partner Registration",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFFC2410C)
                        )
                        Text(
                            text = "Submit a formal credential packet to register as a Landlord, Leasing Agent or Tenant occupant.",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24)),
                            shape = RoundedCornerShape(10.dp),
                            onClick = onRegisterClick,
                            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("signup_redirect_button")
                        ) {
                            Icon(Icons.Filled.GroupAdd, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Registration Wizard", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// --------------------------------------------------------------------------------------------------
// ADVANCED MULTI-STEP REGISTER PROCESS DIALOG
// --------------------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterUserDialog(
    onDismiss: () -> Unit,
    onRegister: (String, String, String, String, String, String) -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1 = Select role format, 2 = Fill credentials, 3 = Transmit success
    var selectedRole by remember { mutableStateOf("TENANT") }
    
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Progression step line indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (step >= 1) Color(0xFF1E1E24) else Color.LightGray))
                    Box(modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (step >= 2) Color(0xFF1E1E24) else Color.LightGray))
                    Box(modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (step >= 3) Color(0xFF1E1E24) else Color.LightGray))
                }

                if (step == 1) {
                    Text(
                        text = "Portal Role Selection",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E1E24)
                    )
                    Text(
                        text = "Choose the operational framework matching your desired account type:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    // Role Cards
                    listOf(
                        Triple("TENANT", Icons.Filled.Person, "Occupy Units, pay rent bills on schedules, generate digital door locking visitor codes & log repair dispatches."),
                        Triple("AGENT", Icons.Filled.SupportAgent, "Administer leasing operations, send occupant dispatches, process facility complaints & authorize visit logs."),
                        Triple("LANDLORD", Icons.Filled.RealEstateAgent, "Audit long-term yield assets, receive compiled automated disbursements & issue general notices.")
                    ).forEach { (rLabel, rIcon, rDesc) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRole = rLabel },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedRole == rLabel) Color(0xFF1E1E24) else Color(0xFFF4F4F6)
                            ),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (selectedRole == rLabel) Color(0xFF1E1E24) else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                             ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedRole == rLabel) Color.White.copy(alpha = 0.2f) else Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = rIcon,
                                        contentDescription = null,
                                        tint = if (selectedRole == rLabel) Color.White else Color(0xFF1E1E24),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rLabel,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (selectedRole == rLabel) Color.White else Color(0xFF1E1E24)
                                    )
                                    Text(
                                        text = rDesc,
                                        fontSize = 10.sp,
                                        color = if (selectedRole == rLabel) Color.White.copy(alpha = 0.8f) else Color.Gray,
                                        lineHeight = 13.sp
                                    )
                                }
                            }
                        }
                    }
                } else if (step == 2) {
                    Text(
                        text = "Partner Dossier Form",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E1E24)
                    )
                    Text(
                        text = "Fill out details below. These credentials will be stored securely for authentication upon admin approval.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    if (error.isNotEmpty()) {
                        Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("register_name"),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth().testTag("register_email"),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("register_phone"),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = usernameInput,
                            onValueChange = { usernameInput = it },
                            label = { Text("Desired Username") },
                            modifier = Modifier.weight(1f).testTag("register_username"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Portal Password") },
                            modifier = Modifier.weight(1f).testTag("register_password"),
                            singleLine = true
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEFF6FF))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Selected Role: $selectedRole (Locks until Super Admin approves)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8)
                        )
                    }
                } else {
                    // Step 3: Success Confirmation Screen
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD1E7DD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = "Dossier Dispatched",
                                tint = Color(0xFF0F5132),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(
                            text = "Account Application Dispatched",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E1E24)
                        )

                        Text(
                            text = "Your operator registration dossier has been locked and compiled to the database and transmitted safely to:",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                        ) {
                            Text(
                                text = "tosindf@gmail.com",
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                color = Color(0xFF1E1E24)
                            )
                        }

                        Text(
                            text = "Login credentials for username '${usernameInput}' will authorize automatically once evaluated and approved by the Super Admin.",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step == 1) {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24)),
                        onClick = { step = 2 }
                    ) {
                        Text("Next")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(14.dp))
                    }
                } else if (step == 2) {
                    TextButton(onClick = { step = 1 }, modifier = Modifier.padding(end = 8.dp)) {
                        Text("Modify Role", color = Color.Gray)
                    }
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24)),
                        onClick = {
                            if (name.isBlank() || email.isBlank() || phone.isBlank() || usernameInput.isBlank() || passwordInput.isBlank()) {
                                error = "Please complete all fields, including secure username and password."
                            } else {
                                onRegister(name, email, selectedRole, phone, usernameInput, passwordInput)
                                step = 3
                            }
                        }
                    ) {
                        Text("Register Profile")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.Check, null, modifier = Modifier.size(14.dp))
                    }
                } else {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24)),
                        onClick = onDismiss
                    ) {
                        Text("Acknowledge & Exit")
                    }
                }
            }
        },
        dismissButton = {
            if (step < 3) {
                TextButton(onClick = onDismiss) {
                    Text("Decline Request", color = Color.Gray)
                }
            }
        }
    )
}

// --------------------------------------------------------------------------------------------------
// TENANT PORTAL
// --------------------------------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TenantDashboard(
    tab: String,
    viewModel: PropertyViewModel,
    properties: List<Property>,
    complaints: List<Complaint>,
    payments: List<Payment>,
    notices: List<Notice>,
    guests: List<GuestAccess>
) {
    if (properties.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(
                    imageVector = Icons.Filled.HolidayVillage,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("No properties linked to your renting profile.", fontWeight = FontWeight.Bold)
                Text("Contact your property agent to assign an asset to your profile.", color = Color.Gray, fontSize = 13.sp)
            }
        }
        return
    }

    val myProp = properties.first() // Tenant usually rents 1 primary property
    var showLeaseDetailDialog by remember { mutableStateOf(false) }

    if (showLeaseDetailDialog) {
        AlertDialog(
            onDismissRequest = { showLeaseDetailDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Apartment, "Asset", tint = MaterialTheme.colorScheme.primary)
                    Text("Leased Asset Details", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Property: ${myProp.name}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("Full Address: ${myProp.address}", fontSize = 13.sp, color = Color.Gray)
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Monthly Rent", fontSize = 13.sp, color = Color.Gray)
                        Text("₦${myProp.rentAmount}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Outstanding Balance", fontSize = 13.sp, color = Color.Gray)
                        Text("₦${myProp.outstandingRent}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if(myProp.outstandingRent > 0) Color.Red else Color.Green)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lease Status", fontSize = 13.sp, color = Color.Gray)
                        Text("ACTIVE", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F5132))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Portfolio Officer ID", fontSize = 13.sp, color = Color.Gray)
                        Text("#${myProp.agentId}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    HorizontalDivider()
                    Text("Need help? Click below to immediately start chatting with your Portfolio Manager.", fontSize = 11.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaseDetailDialog = false
                        viewModel.setTab("chat")
                    }
                ) {
                    Icon(Icons.Filled.Chat, "Chat")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Message Portfolio Manager")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaseDetailDialog = false }) {
                    Text("Dismiss")
                }
            }
        )
    }

    when (tab) {
        "home" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Rent demand notices appear as a real-time responsive modal/prompt on Tenant Home
                val activeDemands = notices.filter { it.type == "DEMAND_NOTICE" && it.status == "PENDING" }
                if (activeDemands.isNotEmpty()) {
                    items(activeDemands) { alert ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("tenant_demand_prompt")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = alert.title,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 16.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = alert.message,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Requested Payout: \$" + alert.linkedAmount.toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { viewModel.handleNoticeAction(alert.id, false) }) {
                                        Text("Dismiss", color = MaterialTheme.colorScheme.error)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.submitPayment(myProp.id, alert.linkedAmount, "Card (Instant Pay)")
                                            viewModel.handleNoticeAction(alert.id, true)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {
                                        Text("Pay Instantly", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Hello, ${viewModel.currentUser.value?.name ?: "Renter"}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Welcome to your Tenant Portal. Simplify payments & facilities.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                // Tenancy countdown card for Tenant
                item {
                    val tenantUser = viewModel.currentUser.value
                    if (tenantUser != null) {
                        val leaseEnd = tenantUser.leaseEndTimestamp
                        if (leaseEnd > 0) {
                            val remainingMs = leaseEnd - System.currentTimeMillis()
                            val remainingDays = (remainingMs / (24 * 60 * 60 * 1000L)).toInt().coerceAtLeast(0)
                            val remainingMonths = remainingDays / 30
                            val remainingDaysAfterMonths = remainingDays % 30
                            val remainingStr = if (remainingDays > 0) {
                                "${if (remainingMonths > 0) "$remainingMonths Mo " else ""}$remainingDaysAfterMonths Days"
                            } else "Lease Expired"
                            
                            var isExpanded by remember { mutableStateOf(false) }
                            
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tenant_rent_countdown_card"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { isExpanded = !isExpanded },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Timer,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = "Tenancy & Lease Countdown",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = if (isExpanded) {
                                                        "Lease Category: ${tenantUser.tenancyPeriod}"
                                                    } else {
                                                        "Period: ${tenantUser.tenancyPeriod} • $remainingDays Days Left"
                                                    },
                                                    fontSize = 11.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = "Toggle countdown visibility",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    
                                    if (isExpanded) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        
                                        val fullTermDays = if (tenantUser.tenancyPeriod.contains("6")) 180f else 365f
                                        val progressFraction = (remainingDays.toFloat() / fullTermDays).coerceIn(0f, 1f)
                                        
                                        LinearProgressIndicator(
                                            progress = progressFraction,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = when {
                                                remainingDays <= 7 -> MaterialTheme.colorScheme.error
                                                remainingDays <= 30 -> Color(0xFFFFD166)
                                                else -> MaterialTheme.colorScheme.primary
                                            }
                                        )
                                        
                                        Spacer(modifier = Modifier.height(12.dp))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Time Remaining",
                                                    style = TextStyle(fontSize = 11.sp, color = Color.Gray)
                                                )
                                                Text(
                                                    text = remainingStr,
                                                    style = TextStyle(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 18.sp,
                                                        color = if (remainingDays <= 7) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                )
                                            }
                                            
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        when {
                                                            remainingDays <= 7 -> MaterialTheme.colorScheme.errorContainer
                                                            remainingDays <= 30 -> Color(0xFFFFF3CD)
                                                            else -> Color(0xFFD1E7DD)
                                                        }
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "$remainingDays Days Left",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = when {
                                                        remainingDays <= 7 -> MaterialTheme.colorScheme.onErrorContainer
                                                        remainingDays <= 30 -> Color(0xFF856404)
                                                        else -> Color(0xFF0F5132)
                                                    }
                                                )
                                            }
                                        }
                                        
                                        if (remainingDays <= 30) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Info,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Critical Notice: Please submit renewal or vacancy request to agent Marcus.",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.error,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Property metadata card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLeaseDetailDialog = true },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Apartment, null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(myProp.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                                    Text(myProp.address, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = Color.White.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Contracted monthly rent", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                    Text("$${myProp.rentAmount}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Pending Outstanding dues", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                    Text("$${myProp.outstandingRent}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = if (myProp.outstandingRent > 0) Color(0xFFFFD166) else Color(0xFF06D6A0))
                                }
                            }

                            if (myProp.outstandingRent > 0) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.setTab("payments") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Payment, "Pay")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Pay Pending Dues Now", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Quick statistics/activities
                item {
                    Text("Facilities & Access quick summary", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f).clickable { viewModel.setTab("complaints") },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Icon(Icons.Filled.Engineering, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Lodged tickets", fontSize = 12.sp, color = Color.Gray)
                                Text("${complaints.size} Complaints", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f).clickable { viewModel.setTab("guests") },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Icon(Icons.Filled.VpnKey, null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Visitor Passes", fontSize = 12.sp, color = Color.Gray)
                                Text("${guests.size} Codes", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
        "complaints" -> {
            TenantComplaintsScreen(viewModel = viewModel, complaints = complaints, propertyId = myProp.id)
        }
        "payments" -> {
            TenantPaymentsScreen(viewModel = viewModel, payments = payments, property = myProp)
        }
        "guests" -> {
            TenantGuestsScreen(viewModel = viewModel, guests = guests, propertyId = myProp.id)
        }
        "chat" -> {
            ChatWindow(viewModel = viewModel)
        }
    }
}

// --------------------------------------------------------------------------------------------------
// TENANT COMPLAINTS TAB (MAINTENANCE REQUEST CENTER)
// --------------------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantComplaintsScreen(viewModel: PropertyViewModel, complaints: List<Complaint>, propertyId: Int) {
    val currentUserState by viewModel.currentUser.collectAsStateWithLifecycle()
    val activeUser = currentUserState
    
    var showDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Plumbing") }
    var prioritySelected by remember { mutableStateOf("Medium") }
    var preferredSlot by remember { mutableStateOf("Morning") }
    var description by remember { mutableStateOf("") }
    var activeComplaintDetail by remember { mutableStateOf<Complaint?>(null) }
    var statusFilter by remember { mutableStateOf("All") }

    // Helper to parse priority and slot out of formatted description
    fun getComplaintPriority(desc: String): String {
        return when {
            desc.contains("[Priority: High]") -> "High"
            desc.contains("[Priority: Low]") -> "Low"
            else -> "Medium"
        }
    }

    fun getComplaintSlot(desc: String): String {
        return when {
            desc.contains("[Slot: Morning]") -> "Morning (8 AM - 12 PM)"
            desc.contains("[Slot: Afternoon]") -> "Afternoon (12 PM - 4 PM)"
            desc.contains("[Slot: Evening]") -> "Evening (4 PM - 8 PM)"
            else -> "Any time"
        }
    }

    fun getCleanDescription(desc: String): String {
        return desc
            .replace("[Priority: High]", "")
            .replace("[Priority: Medium]", "")
            .replace("[Priority: Low]", "")
            .replace("[Slot: Morning]", "")
            .replace("[Slot: Afternoon]", "")
            .replace("[Slot: Evening]", "")
            .trim()
    }

    // Filtered complaints list
    val filteredComplaints = remember(complaints, statusFilter) {
        if (statusFilter == "All") complaints
        else complaints.filter { it.status.equals(statusFilter, ignoreCase = true) }
    }

    // Statistics counts
    val pendingCount = complaints.count { it.status == "PENDING" }
    val progressCount = complaints.count { it.status == "IN_PROGRESS" }
    val resolvedCount = complaints.count { it.status == "RESOLVED" }

    if (activeComplaintDetail != null) {
        val complaint = activeComplaintDetail!!
        val parsedPriority = getComplaintPriority(complaint.description)
        val parsedSlot = getComplaintSlot(complaint.description)
        val cleanDesc = getCleanDescription(complaint.description)
        var nudgeSuccess by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { activeComplaintDetail = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = when (complaint.category) {
                            "Plumbing" -> Icons.Filled.WaterDamage
                            "Electrical" -> Icons.Filled.ElectricalServices
                            "Structural" -> Icons.Filled.Foundation
                            else -> Icons.Filled.Construction
                        },
                        contentDescription = "Ticket Category Icon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Maintenance Ticket Console", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TICKET ID: #TKT-${complaint.id}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when (parsedPriority) {
                                        "High" -> MaterialTheme.colorScheme.errorContainer
                                        "Low" -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$parsedPriority Priority",
                                color = when (parsedPriority) {
                                    "High" -> MaterialTheme.colorScheme.error
                                    "Low" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.secondary
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Text("Issue Focus:", fontSize = 12.sp, color = Color.Gray)
                    Text(complaint.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                    
                    Text("Details:", fontSize = 12.sp, color = Color.Gray)
                    Text(cleanDesc, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    
                    HorizontalDivider()
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Category", fontSize = 13.sp, color = Color.Gray)
                        Text(complaint.category, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Preferred Time Slot", fontSize = 13.sp, color = Color.Gray)
                        Text(parsedSlot, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Current Status", fontSize = 13.sp, color = Color.Gray)
                        Text(
                            text = complaint.status,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = when (complaint.status) {
                                "PENDING" -> Color(0xFFDC3545)
                                "IN_PROGRESS" -> Color(0xFFF1C40F)
                                else -> Color(0xFF2ECC71)
                            }
                        )
                    }

                    val submittedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(complaint.timestamp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Logged Date", fontSize = 13.sp, color = Color.Gray)
                        Text(submittedDate, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Ticket Progress Tracker", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    
                    // Simple workflow visual pipeline
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val currentStep = when (complaint.status) {
                            "PENDING" -> 1
                            "IN_PROGRESS" -> 2
                            else -> 3
                        }

                        // Step 1: Logged
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Step 1 Done",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Logged", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(modifier = Modifier.width(30.dp).height(2.dp).background(if (currentStep >= 2) MaterialTheme.colorScheme.primary else Color.LightGray))

                        // Step 2: Processing
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (currentStep >= 2) Icons.Filled.CheckCircle else Icons.Filled.Circle,
                                contentDescription = "Step 2 State",
                                tint = if (currentStep >= 2) MaterialTheme.colorScheme.primary else Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("In Progress", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(modifier = Modifier.width(30.dp).height(2.dp).background(if (currentStep == 3) MaterialTheme.colorScheme.primary else Color.LightGray))

                        // Step 3: Resolved
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (currentStep == 3) Icons.Filled.CheckCircle else Icons.Filled.Circle,
                                contentDescription = "Step 3 State",
                                tint = if (currentStep == 3) MaterialTheme.colorScheme.primary else Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Resolved", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (nudgeSuccess) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD1E7DD))
                                .padding(8.dp)
                        ) {
                            Text("⚡ Success: Urgent escalation notification sent to manager!", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { nudgeSuccess = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Filled.NotificationsActive, "Escalate", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Escalate & Nudge Manager", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    if (complaint.status != "RESOLVED") {
                        Button(
                            onClick = {
                                viewModel.updateComplaintStatus(complaint.id, "RESOLVED")
                                activeComplaintDetail = null
                            },
                            modifier = Modifier.fillMaxWidth().testTag("close_complaint_ticket_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Filled.Cancel, "Resolve", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cancel / Mark as Solved", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { activeComplaintDetail = null }) {
                    Text("Close Panel")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Maintenance & Repair Hub", fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                    Text("Track, submit, and request structural repairs.", fontSize = 13.sp, color = Color.Gray)
                }
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.testTag("lodge_complaint_btn")
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lodge Ticket")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Stats row cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("PENDING", pendingCount, Color(0xFFDC3545)),
                    Triple("IN PROGRESS", progressCount, Color(0xFFF1C40F)),
                    Triple("RESOLVED", resolvedCount, Color(0xFF2ECC71))
                ).forEach { (lbl, cnt, col) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, col.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(lbl, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$cnt", fontSize = 18.sp, fontWeight = FontWeight.Black, color = col)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // -------------------------------------------------------------------------
            // EXPENSES VS BUDGET TRACKER CARD (SHARED PREFS PERSISTENCE)
            // -------------------------------------------------------------------------
            val context = androidx.compose.ui.platform.LocalContext.current
            val sharedPrefs = remember { context.getSharedPreferences("complaints_budget_tracker_prefs", android.content.Context.MODE_PRIVATE) }
            
            var budgetInput by remember { mutableStateOf(sharedPrefs.getFloat("budget_input", 500000f).toString()) }
            var budgetPeriod by remember { mutableStateOf(sharedPrefs.getString("budget_period", "Annual") ?: "Annual") } // "Monthly" or "Annual"
            var savedExpensesStr by remember { mutableStateOf(sharedPrefs.getString("expenses_list", "") ?: "") }
            
            var isEditingBudget by remember { mutableStateOf(false) }
            
            // New Expense Inputs
            var tenantNameInput by remember(activeUser) { mutableStateOf(activeUser?.name ?: "") }
            var expenseCostInput by remember { mutableStateOf("") }
            var expenseDescInput by remember { mutableStateOf("") }
            var expenseCategoryInput by remember { mutableStateOf("Repairs") } // "Repairs" or "Facility Management"
            var expenseSectionExpanded by remember { mutableStateOf(false) }
            var expenseTrackerExpanded by remember { mutableStateOf(true) }
            
            // Helper models and parsers
            val expenseList = remember(savedExpensesStr, activeUser) {
                if (savedExpensesStr.isEmpty()) emptyList()
                else savedExpensesStr.split(";").mapNotNull { row ->
                    val parts = row.split("|")
                    if (parts.size >= 4) {
                        val tName = parts[0]
                        if (activeUser != null && activeUser.role == "TENANT" && !tName.equals(activeUser.name, ignoreCase = true)) {
                            null
                        } else {
                            Triple(parts[0], parts[1], parts[2] to (parts[3].toDoubleOrNull() ?: 0.0))
                        }
                    } else null
                }
            }
            
            // Calculate real-time stats
            val currentBudget = budgetInput.toFloatOrNull() ?: 0f
            val totalExpenseSum = expenseList.sumOf { it.third.second }
            val remainingBalance = currentBudget - totalExpenseSum
            val percentSpent = if (currentBudget > 0) (totalExpenseSum / currentBudget) * 100 else 0.0
            
            Card(
                modifier = Modifier.fillMaxWidth().testTag("tenant_expense_budget_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Header with toggle collapse
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { expenseTrackerExpanded = !expenseTrackerExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text("Repairs & Facility Budget Tracker", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Icon(if (expenseTrackerExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = MaterialTheme.colorScheme.primary)
                    }
                    
                    if (expenseTrackerExpanded) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        
                        // Budget Info Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Budget Limits", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                if (isEditingBudget) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(
                                            value = budgetInput,
                                            onValueChange = { budgetInput = it },
                                            label = { Text("Limit") },
                                            modifier = Modifier.width(90.dp).height(50.dp),
                                            singleLine = true,
                                            textStyle = TextStyle(fontSize = 11.sp),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                        )
                                        // Annual/Monthly Toggle Button
                                        Button(
                                            onClick = {
                                                budgetPeriod = if (budgetPeriod == "Annual") "Monthly" else "Annual"
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text(budgetPeriod, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                        IconButton(onClick = {
                                            sharedPrefs.edit()
                                                .putFloat("budget_input", budgetInput.toFloatOrNull() ?: 0f)
                                                .putString("budget_period", budgetPeriod)
                                                .apply()
                                            isEditingBudget = false
                                        }) {
                                            Icon(Icons.Filled.Check, null, tint = Color.Green, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("₦" + String.format(Locale.getDefault(), "%,.2f", currentBudget), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(budgetPeriod.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { isEditingBudget = true }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Filled.Edit, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Budget Balance Remaining", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "₦" + String.format(Locale.getDefault(), "%,.2f", remainingBalance),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = if (remainingBalance < 0) Color.Red else Color(0xFF10B981)
                                )
                            }
                        }
                        
                        // Progress bar with color code
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val barColor = when {
                                percentSpent >= 90.0 -> Color.Red
                                percentSpent >= 50.0 -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            }
                            LinearProgressIndicator(
                                progress = (percentSpent / 100.0).toFloat().coerceIn(0f, 1f),
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = barColor,
                                trackColor = barColor.copy(alpha = 0.15f)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Spent: ₦" + String.format(Locale.getDefault(), "%,.2f", totalExpenseSum), fontSize = 10.sp, color = Color.Gray)
                                Text(String.format(Locale.getDefault(), "%.1f", percentSpent) + "% Used", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = barColor)
                            }
                        }
                        
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        
                        // Form to add a new Expense record
                        if (expenseSectionExpanded) {
                            Text("LODGE A TENANT BUDGET EXPENSE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            
                            OutlinedTextField(
                                value = tenantNameInput,
                                onValueChange = { tenantNameInput = it },
                                label = { Text("Tenant occupant name") },
                                textStyle = TextStyle(fontSize = 12.sp),
                                leadingIcon = { Icon(Icons.Filled.Person, null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = expenseDescInput,
                                    onValueChange = { expenseDescInput = it },
                                    label = { Text("Leasehold item description") },
                                    textStyle = TextStyle(fontSize = 12.sp),
                                    leadingIcon = { Icon(Icons.Filled.Description, null, modifier = Modifier.size(16.dp)) },
                                    modifier = Modifier.weight(1.3f)
                                )
                                OutlinedTextField(
                                    value = expenseCostInput,
                                    onValueChange = { expenseCostInput = it },
                                    label = { Text("Amount spent") },
                                    textStyle = TextStyle(fontSize = 12.sp),
                                    leadingIcon = { Icon(Icons.Filled.AccountBalance, null, modifier = Modifier.size(16.dp)) },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                )
                            }
                            
                            // Category Select Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Category:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                listOf("Repairs", "Facility Management").forEach { cat ->
                                    val isSelected = expenseCategoryInput == cat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { expenseCategoryInput = cat },
                                        label = { Text(cat, fontSize = 10.sp) }
                                    )
                                }
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        expenseSectionExpanded = false
                                        tenantNameInput = ""
                                        expenseDescInput = ""
                                        expenseCostInput = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Dismiss", fontSize = 11.sp)
                                }
                                
                                Button(
                                    onClick = {
                                        val costVal = expenseCostInput.toDoubleOrNull() ?: 0.0
                                        if (tenantNameInput.isNotBlank() && expenseDescInput.isNotBlank() && costVal > 0) {
                                            val newRow = "${tenantNameInput.trim()}|${expenseDescInput.trim()}|${expenseCategoryInput}|${costVal}"
                                            val newListStr = if (savedExpensesStr.isEmpty()) newRow else "$savedExpensesStr;$newRow"
                                            sharedPrefs.edit().putString("expenses_list", newListStr).apply()
                                            savedExpensesStr = newListStr
                                            
                                            // Reset fields
                                            tenantNameInput = ""
                                            expenseDescInput = ""
                                            expenseCostInput = ""
                                            expenseSectionExpanded = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.5f)
                                ) {
                                    Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Publish Expense", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = { expenseSectionExpanded = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.AddCard, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lodge Repairs / Facility Spent", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        // Scrollable list of spending entries
                        if (expenseList.isNotEmpty()) {
                            Text("TICKET SPENDING ENTRIES (${expenseList.size})", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                expenseList.forEachIndexed { idx, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.first, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text(item.second, fontSize = 10.sp, color = Color.DarkGray)
                                            Text(item.third.first.uppercase(), fontSize = 8.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("₦" + String.format(Locale.getDefault(), "%,.2f", item.third.second), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Red)
                                            IconButton(
                                                onClick = {
                                                    val partsMutable = savedExpensesStr.split(";").toMutableList()
                                                    if (idx in partsMutable.indices) {
                                                        partsMutable.removeAt(idx)
                                                    }
                                                    val res = partsMutable.joinToString(";")
                                                    sharedPrefs.edit().putString("expenses_list", res).apply()
                                                    savedExpensesStr = res
                                                },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, "Delete", tint = Color.Gray, modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filters Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filters:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                listOf("All", "Pending", "In_Progress", "Resolved").forEach { option ->
                    val isSelected = if (option == "In_Progress") statusFilter == "IN_PROGRESS" else statusFilter.equals(option, ignoreCase = true)
                    ElevatedFilterChip(
                        selected = isSelected,
                        onClick = {
                            statusFilter = if (option == "In_Progress") "IN_PROGRESS" else option.uppercase()
                        },
                        label = { Text(option.replace("_", " "), fontSize = 11.sp) },
                        modifier = Modifier.testTag("tenant_filter_$option")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredComplaints.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(40.dp)) {
                        Icon(Icons.Filled.Construction, null, modifier = Modifier.size(54.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No tickets logged in this category.", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        Text("If you notice broken faucets, appliances, or lights, click 'Lodge Ticket' to log a request.", textAlign = TextAlign.Center, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredComplaints) { complaint ->
                        val itemPriority = getComplaintPriority(complaint.description)
                        val itemCleanDesc = getCleanDescription(complaint.description)

                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeComplaintDetail = complaint }
                                .testTag("tenant_complaint_item_${complaint.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp, 
                                when (complaint.status) {
                                    "PENDING" -> Color(0xFFDC3545).copy(alpha = 0.3f)
                                    "IN_PROGRESS" -> Color(0xFFF1C40F).copy(alpha = 0.3f)
                                    else -> Color(0xFF2ECC71).copy(alpha = 0.3f)
                                }
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = when (complaint.category) {
                                                "Plumbing" -> Icons.Filled.WaterDamage
                                                "Electrical" -> Icons.Filled.ElectricalServices
                                                "Structural" -> Icons.Filled.Foundation
                                                else -> Icons.Filled.Construction
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = complaint.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (complaint.status) {
                                                    "PENDING" -> Color(0xFFFCE8E6)
                                                    "IN_PROGRESS" -> Color(0xFFFEF3D6)
                                                    else -> Color(0xFFE6F4EA)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = complaint.status,
                                            color = when (complaint.status) {
                                                "PENDING" -> Color(0xFFC5221F)
                                                "IN_PROGRESS" -> Color(0xFFB06000)
                                                else -> Color(0xFF137333)
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = itemCleanDesc,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Category: ${complaint.category} • Logged: " + SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(complaint.timestamp)),
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                    
                                    Text(
                                        text = "$itemPriority Priority",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = when (itemPriority) {
                                            "High" -> Color(0xFFC5221F)
                                            "Low" -> MaterialTheme.colorScheme.primary
                                            else -> Color(0xFFB06000)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Lodge New Maintenance Ticket", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Summarized focus (e.g. Broken pipe in kitchen)") },
                        modifier = Modifier.fillMaxWidth().testTag("complaint_title_field")
                    )

                    Text("Issue Category:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Plumbing", "Electrical", "Structural", "Other").forEach { cat ->
                            ElevatedFilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                modifier = Modifier.testTag("complaint_cat_$cat")
                            )
                        }
                    }

                    Text("Issue Urgency (Priority Level):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Low", "Medium", "High").forEach { pri ->
                            OutlinedButton(
                                onClick = { prioritySelected = pri },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (prioritySelected == pri) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).testTag("priority_selection_btn_$pri")
                            ) {
                                Text(pri, fontSize = 11.sp)
                            }
                        }
                    }

                    Text("Preferred Repair/Inspection Window:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Morning", "Afternoon", "Evening").forEach { slotOption ->
                            OutlinedButton(
                                onClick = { preferredSlot = slotOption },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (preferredSlot == slotOption) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).testTag("slot_selection_btn_$slotOption")
                            ) {
                                Text(slotOption, fontSize = 11.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Complete description of defect/damage...") },
                        placeholder = { Text("List what appliances/pipes are leaking, defect specifics, and special instructions if out.") },
                        modifier = Modifier.fillMaxWidth().height(100.dp).testTag("complaint_desc_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotEmpty() && description.isNotEmpty()) {
                            // Construct description block with tags for priority and slot
                            val compositeDescription = "[Priority: $prioritySelected] [Slot: $preferredSlot] $description"
                            viewModel.submitComplaint(propertyId, title, compositeDescription, category)
                            showDialog = false
                            title = ""
                            description = ""
                            prioritySelected = "Medium"
                            preferredSlot = "Morning"
                        }
                    },
                    modifier = Modifier.testTag("submit_complaint_btn")
                ) {
                    Text("Submit Ticket")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}


// --------------------------------------------------------------------------------------------------
// TENANT PAYMENTS TAB
// --------------------------------------------------------------------------------------------------
@Composable
fun TenantPaymentsScreen(viewModel: PropertyViewModel, payments: List<Payment>, property: Property) {
    var showPayDialog by remember { mutableStateOf(false) }
    var payAmount by remember { mutableStateOf(property.outstandingRent.toString()) }
    var paymentMethod by remember { mutableStateOf("Bank Transfer") }
    var selectedPaymentToken by remember { mutableStateOf<Payment?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") } // "All", "Disbursed", "Pending"
    var methodFilter by remember { mutableStateOf("All") } // "All", "Card", "Transfer", "Apple Pay"

    if (selectedPaymentToken != null) {
        val pay = selectedPaymentToken!!
        var exportReceiptMessage by remember { mutableStateOf(false) }
        var isDisputed by remember { mutableStateOf(false) }
        
        AlertDialog(
            onDismissRequest = { selectedPaymentToken = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Receipt, "Receipt", tint = MaterialTheme.colorScheme.primary)
                    Text("Secure Payment Receipt", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("TRANS-REF: ${pay.reference}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text("Total Amount: \$${pay.amount}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Base Unit Rent Charge", fontSize = 13.sp, color = Color.Gray)
                        Text("\$${pay.amount * 0.90}", fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Facilities Levy & Trash", fontSize = 13.sp, color = Color.Gray)
                        Text("\$${pay.amount * 0.08}", fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("M3 System Processing Fee", fontSize = 13.sp, color = Color.Gray)
                        Text("\$${pay.amount * 0.02}", fontSize = 13.sp)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payment Channel", fontSize = 13.sp, color = Color.Gray)
                        Text(pay.paymentMethod, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Disbursed to Landlord", fontSize = 13.sp, color = Color.Gray)
                        Text(if (pay.isDisbursed) "Processed Yes" else "Held in Escrow", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if(pay.isDisbursed) Color.Green else Color.Blue)
                    }
                    val formattedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(pay.timestamp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Timestamp", fontSize = 13.sp, color = Color.Gray)
                        Text(formattedDate, fontSize = 13.sp)
                    }
                    
                    if (exportReceiptMessage) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(8.dp)
                        ) {
                            Text("📄 PDF Receipt exported to offline files successfully!", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (isDisputed) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(8.dp)
                        ) {
                            Text("⚠️ Transaction marked as disputed. Our support and your property manager have been raised on Slack!", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { exportReceiptMessage = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Filled.Download, "Download")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export PDF Token", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { isDisputed = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.Warning, "Dispute")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Initiate Dispute Thread", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPaymentToken = null }) {
                    Text("Dismiss Dialogue")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Rent Payment Executive", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Outstanding balance is ₦${property.outstandingRent}.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showPayDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("rent_now_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.AccountBalance, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Make Custom Payment", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            // Collapsible Outstanding Balance detailed breakdown for Tenant
            var isLedgerExpanded by remember { mutableStateOf(false) }
            val unitPayments = payments.filter { it.propertyId == property.id }
            val totalPaidInCycle = unitPayments.sumOf { it.amount }
            
            Card(
                modifier = Modifier.fillMaxWidth().testTag("tenant_outstanding_details_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isLedgerExpanded = !isLedgerExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.primary)
                            Text("Your Outstanding Dues Ledger", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Icon(
                            imageVector = if (isLedgerExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Expand Ledger Details"
                        )
                    }
                    
                    if (isLedgerExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Monthly Contracted Rent", fontSize = 13.sp, color = Color.Gray)
                            Text("₦${property.rentAmount}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Paid This Cycle", fontSize = 13.sp, color = Color.Gray)
                            Text("₦${totalPaidInCycle}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF10B981))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Remaining Outstanding Balance", fontSize = 13.sp, color = Color.Gray)
                            Text(
                                text = "₦${property.outstandingRent}", 
                                fontWeight = FontWeight.ExtraBold, 
                                fontSize = 14.sp, 
                                color = if (property.outstandingRent > 0) Color.Red else Color.Green
                            )
                        }
                        
                        if (property.outstandingRent > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "⚠️ You have a remaining dues balance of $${property.outstandingRent}. Please clear this outstanding balance to avoid late payment references.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFD1E7DD))
                                    .padding(8.dp)
                                ) {
                                    Text(
                                        text = "✅ Your account is in perfect standing! No outstanding balances.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF0F5132),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Transaction History & Receipts", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
            Text("Verify past payments, status, and download modern receipt tokens securely.", fontSize = 12.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar for transactions
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Reference, Channel, or Amount") },
                leadingIcon = { Icon(Icons.Filled.Search, "Search", tint = Color.Gray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, "Clear", tint = Color.Gray)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("tenant_payments_search_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter row for Status
            Text("Filter Status:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Disbursed", "Pending").forEach { label ->
                    val isSelected = statusFilter == label
                    val chipLabel = when (label) {
                        "Disbursed" -> "Disbursed to Owner"
                        "Pending" -> "Held by Agent"
                        else -> "All Status"
                    }
                    val icon = when (label) {
                        "Disbursed" -> Icons.Filled.CheckCircle
                        "Pending" -> Icons.Filled.AccessTime
                        else -> Icons.Filled.FilterList
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { statusFilter = label },
                        leadingIcon = { Icon(icon, null, modifier = Modifier.size(14.dp)) },
                        label = { Text(chipLabel, fontSize = 11.sp) },
                        modifier = Modifier.testTag("tenant_filter_status_${label.lowercase(Locale.US)}")
                    )
                }
            }

            // Filter row for Method
            Text("Payment Method:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Card", "Transfer", "Apple Pay").forEach { label ->
                    val isSelected = methodFilter == label
                    FilterChip(
                        selected = isSelected,
                        onClick = { methodFilter = label },
                        label = { Text(if (label == "All") "All Methods" else label, fontSize = 11.sp) },
                        modifier = Modifier.testTag("tenant_filter_method_${label.lowercase(Locale.US).replace(" ", "_")}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filtering calculations
            val filteredPayments = payments.filter { pay ->
                val matchesSearch = searchQuery.isEmpty() ||
                        pay.reference.contains(searchQuery, ignoreCase = true) ||
                        pay.paymentMethod.contains(searchQuery, ignoreCase = true) ||
                        "%.2f".format(Locale.US, pay.amount).contains(searchQuery) ||
                        pay.amount.toString().contains(searchQuery)

                val matchesStatus = when (statusFilter) {
                    "Disbursed" -> pay.isDisbursed
                    "Pending" -> !pay.isDisbursed
                    else -> true
                }

                val matchesMethod = when (methodFilter) {
                    "Card" -> pay.paymentMethod.contains("Card", ignoreCase = true)
                    "Transfer" -> pay.paymentMethod.contains("Transfer", ignoreCase = true)
                    "Apple Pay" -> pay.paymentMethod.contains("Apple Pay", ignoreCase = true)
                    else -> true
                }

                matchesSearch && matchesStatus && matchesMethod
            }

            // Stats summary for transparency
            val totalMatchedAmount = filteredPayments.sumOf { it.amount }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Viewing ${filteredPayments.size} of ${payments.size} records",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Total Cleared: $${"%.2f".format(Locale.US, totalMatchedAmount)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (filteredPayments.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.ReceiptLong, null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No payment receipts found.", fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("Try adjusting your search query or status filter.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPayments) { pay ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tenant_payment_card_${pay.id}")
                                .clickable { selectedPaymentToken = pay },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Processed: \$${"%.2f".format(Locale.US, pay.amount)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Ref: ${pay.reference}  •  ${pay.paymentMethod}",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(pay.timestamp)),
                                        fontSize = 11.sp,
                                        color = Color.LightGray
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (pay.isDisbursed) Color(0xFFD1E7DD) else Color(0xFFCCE5FF)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (pay.isDisbursed) "Disbursed to Owner" else "Held by Agent",
                                        color = if (pay.isDisbursed) Color(0xFF0F5132) else Color(0xFF004085),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPayDialog) {
        AlertDialog(
            onDismissRequest = { showPayDialog = false },
            title = { Text("Real Rent Payment Terminal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = payAmount,
                        onValueChange = { payAmount = it },
                        label = { Text("Payment Payout ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("pay_amount_input")
                    )

                    Text("Underlying Bank Processor Source:")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Card", "Transfer", "Apple Pay").forEach { code ->
                            FilterChip(
                                selected = paymentMethod == code,
                                onClick = { paymentMethod = code },
                                label = { Text(code) },
                                modifier = Modifier.testTag("pay_chip_$code")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = payAmount.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            viewModel.submitPayment(property.id, amount, paymentMethod)
                            showPayDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_rent_payment_btn")
                ) {
                    Text("Complete Secured Rent")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPayDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --------------------------------------------------------------------------------------------------
// TENANT GUESTS TAB
// --------------------------------------------------------------------------------------------------
@Composable
fun TenantGuestsScreen(viewModel: PropertyViewModel, guests: List<GuestAccess>, propertyId: Int) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("Friend Visit") }
    var hours by remember { mutableStateOf("24") }
    var activePassSelector by remember { mutableStateOf<GuestAccess?>(null) }

    if (activePassSelector != null) {
        val pass = activePassSelector!!
        var shareMessageSuccess by remember { mutableStateOf(false) }
        var gateSimulationSuccess by remember { mutableStateOf(false) }
        
        AlertDialog(
            onDismissRequest = { activePassSelector = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.VpnKey, "Key", tint = MaterialTheme.colorScheme.primary)
                    Text("Digital Guest Keycard", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PASS ID: #GA-${pass.id}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text("Guest: ${pass.guestName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Purpose: ${pass.purpose}", fontSize = 13.sp)
                    HorizontalDivider()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pass.passcode,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Authorization Status", fontSize = 13.sp, color = Color.Gray)
                        val isPassActive = pass.status == "ACTIVE" && pass.validUntil > System.currentTimeMillis()
                        Text(if (isPassActive) "ACTIVE & VALID" else "EXPIRED/REVOKED", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if(isPassActive) Color.Green else Color.Red)
                    }
                    val expiryString = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(pass.validUntil))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Expiration Limit", fontSize = 13.sp, color = Color.Gray)
                        Text(expiryString, fontSize = 13.sp)
                    }
                    
                    if (shareMessageSuccess) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(8.dp)
                        ) {
                            Text("📱 Guest passcode copied and formatted for SMS sharing!", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (gateSimulationSuccess) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD1E7DD))
                                .padding(8.dp)
                        ) {
                            Text("🔓 Simulating Lock System request: Pedestrian Barrier Gate successfully opened!", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { shareMessageSuccess = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Filled.Share, "Share")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Transmit Passcode", fontWeight = FontWeight.Bold)
                    }
                    val isPassActive = pass.status == "ACTIVE" && pass.validUntil > System.currentTimeMillis()
                    if (isPassActive) {
                        Button(
                            onClick = { gateSimulationSuccess = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E40AF))
                        ) {
                            Icon(Icons.Filled.DoorSliding, "Open")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simulate Gate Unlocking", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { activePassSelector = null }) {
                    Text("Close")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Access Control & Keys", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Provide guest entry passcodes securely.", fontSize = 13.sp, color = Color.Gray)
                }
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.testTag("generate_code_tab_btn")
                ) {
                    Icon(Icons.Filled.Key, null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Pass")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (guests.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.LockOpen, null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No entry codes created.", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        Text("Press the button to generate gate passcodes.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(guests) { key ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activePassSelector = key },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(key.guestName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(key.purpose, fontSize = 13.sp, color = Color.Gray)
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (key.status == "ACTIVE" && key.validUntil > System.currentTimeMillis()) Color(0xFFD1E7DD)
                                                else Color(0xFFF8D7DA)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (key.status == "ACTIVE" && key.validUntil > System.currentTimeMillis()) "ACTIVE PASS" else "EXPIRED",
                                            color = if (key.status == "ACTIVE" && key.validUntil > System.currentTimeMillis()) Color(0xFF0F5132) else Color(0xFF842029),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.QrCode, null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "GUEST PASSCODE: ${key.passcode}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp,
                                            letterSpacing = 1.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Expires: " + SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(key.validUntil)),
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    
                                    if (key.status == "ACTIVE" && key.validUntil > System.currentTimeMillis()) {
                                        TextButton(
                                            onClick = { viewModel.revokeGuestAccess(key.id) },
                                            modifier = Modifier.testTag("revoke_code_${key.id}")
                                        ) {
                                            Text("Revoke Entry", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Generate Secure Visitor Key") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Visitor / Driver / Courier Name") },
                        modifier = Modifier.fillMaxWidth().testTag("guest_name_field")
                    )

                    OutlinedTextField(
                        value = purpose,
                        onValueChange = { purpose = it },
                        label = { Text("Purpose of Access") },
                        modifier = Modifier.fillMaxWidth().testTag("guest_purpose_field")
                    )

                    OutlinedTextField(
                        value = hours,
                        onValueChange = { hours = it },
                        label = { Text("Hours Valid (e.g., 2, 12, 24)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("guest_hours_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hrInt = hours.toIntOrNull() ?: 24
                        if (name.isNotEmpty() && purpose.isNotEmpty()) {
                            viewModel.generateGuestAccess(name, purpose, hrInt, propertyId)
                            showDialog = false
                            name = ""
                            purpose = ""
                        }
                    },
                    modifier = Modifier.testTag("submit_guest_code_btn")
                ) {
                    Text("Generate Lock Code")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --------------------------------------------------------------------------------------------------
// DIRECT CHAT BETWEEN TENANT AND AGENT
// --------------------------------------------------------------------------------------------------
@Composable
fun ChatWindow(viewModel: PropertyViewModel) {
    val userState by viewModel.currentUser.collectAsStateWithLifecycle()
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    var rawText by remember { mutableStateOf("") }
    
    val focusManager = LocalFocusManager.current

    val activeUser = userState ?: return

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (activeUser.role == "AGENT") {
            val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
            val tenants = allUsers.filter { it.role == "TENANT" }
            val selectedTenantId by viewModel.selectedTenantIdForAgent.collectAsStateWithLifecycle()
            val activeTenant = tenants.firstOrNull { it.id == selectedTenantId } ?: tenants.firstOrNull()
            var dropdownExpanded by remember { mutableStateOf(false) }

            if (activeTenant != null && selectedTenantId == null) {
                // Initialize selection
                viewModel.selectTenantForAgentChat(activeTenant.id)
            }
            
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Active Chat Tenant",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Active Chat Recipient",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = activeTenant?.name ?: "No Tenant Selected",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    Box {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("agent_select_tenant_btn")
                        ) {
                            Text("Change Target", fontSize = 12.sp)
                            Icon(Icons.Filled.ArrowDropDown, null, modifier = Modifier.size(16.dp))
                        }
                        
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            tenants.forEach { tenant ->
                                DropdownMenuItem(
                                    text = { 
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (tenant.id == activeTenant?.id) Icons.Filled.Check else Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = if (tenant.id == activeTenant?.id) MaterialTheme.colorScheme.secondary else Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(tenant.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Text(tenant.email, fontSize = 11.sp, color = Color.Gray)
                                            }
                                        }
                                    },
                                    onClick = {
                                        dropdownExpanded = false
                                        viewModel.selectTenantForAgentChat(tenant.id)
                                    },
                                    modifier = Modifier.testTag("agent_select_tenant_option_${tenant.name.replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }
            }
        }

        val allUsersForBanner by viewModel.allUsers.collectAsStateWithLifecycle()
        val selectedTenantIdForBanner by viewModel.selectedTenantIdForAgent.collectAsStateWithLifecycle()
        val tenantsForBanner = allUsersForBanner.filter { it.role == "TENANT" }
        val activeTenantForBanner = tenantsForBanner.firstOrNull { it.id == selectedTenantIdForBanner } ?: tenantsForBanner.firstOrNull()

        val partnerName = if (activeUser.role == "TENANT") {
            "Marcus Vance (Property Agent/Manager)"
        } else {
            "${activeTenantForBanner?.name ?: "Tenant"} (Tenant Rent Occupant)"
        }

        // Top Banner illustrating who we are talking to
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (activeUser.role == "TENANT") Icons.Filled.SupportAgent else Icons.Filled.Person,
                        contentDescription = "Chat partner",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = partnerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text("Standard Office Communications  •  Online", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Check if Chat Rights are granted for this tenant. 
        // This addresses "depending on who right has been given to chat with"
        if (activeUser.role == "TENANT" && !activeUser.isChatEnabled) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(Icons.Filled.CommentsDisabled, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Chat Capability Blocked", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your property manager has currently revoked instant communication settings for this unit. Please initiate complaints on the maintenance tab directly.",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            // Chat Message list
            Box(modifier = Modifier.weight(1f)) {
                if (chatHistory.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No message logs active. Type a message below.", color = Color.LightGray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(chatHistory) { msg ->
                            val isMyMsg = msg.senderRole == activeUser.role
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMyMsg) Arrangement.End else Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = if (isMyMsg) 16.dp else 4.dp,
                                                bottomEnd = if (isMyMsg) 4.dp else 16.dp
                                            )
                                        )
                                        .background(
                                            if (isMyMsg) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .padding(12.dp)
                                        .widthIn(max = 260.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = msg.message,
                                            color = if (isMyMsg) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(msg.timestamp)),
                                            fontSize = 9.sp,
                                            color = if (isMyMsg) Color.White.copy(alpha = 0.6f) else Color.Gray,
                                            modifier = Modifier.align(Alignment.End)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Text Input Send row
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text("Formulate inquiries...") },
                    modifier = Modifier.weight(1f).testTag("chat_input_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FloatingActionButton(
                    onClick = {
                        if (rawText.isNotBlank()) {
                            viewModel.sendChatMessage(rawText)
                            rawText = ""
                            focusManager.clearFocus()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.size(48.dp).testTag("chat_send_fab_btn"),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Filled.Send, null, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// --------------------------------------------------------------------------------------------------
// AGENT / FACILITY PROPERTY MANAGER PORTAL
// --------------------------------------------------------------------------------------------------
@Composable
fun AgentDashboard(
    tab: String,
    viewModel: PropertyViewModel,
    allUsers: List<User>,
    properties: List<Property>,
    complaints: List<Complaint>,
    payments: List<Payment>,
    notices: List<Notice>
) {
    var showAddTenantDialog by remember { mutableStateOf(false) }
    var showAddPropertyDialog by remember { mutableStateOf(false) }
    var selectedProfileTenant by remember { mutableStateOf<User?>(null) }
    var activePropertyAgentControl by remember { mutableStateOf<Property?>(null) }
    var propertiesCollapsed by remember { mutableStateOf(false) }
    var tenantsCollapsed by remember { mutableStateOf(false) }
    var landlordsCollapsed by remember { mutableStateOf(false) }
    var expandedLandlords by remember { mutableStateOf(setOf<Int>()) }
    var tenantSortOrder by remember { mutableStateOf("NAME") } // "NAME", "RENT", "MONTH"

    val tenants = remember(allUsers) { allUsers.filter { it.role == "TENANT" } }
    val sortedTenants = remember(tenants, tenantSortOrder, properties) {
        when (tenantSortOrder) {
            "RENT" -> tenants.sortedByDescending { t ->
                if (t.amountPaidPeriod > 0.0) t.amountPaidPeriod else (properties.firstOrNull { it.tenantId == t.id }?.rentAmount ?: 0.0)
            }
            "MONTH" -> tenants.sortedByDescending { t ->
                val period = t.tenancyPeriod
                val num = period.trim().split(" ").firstOrNull()?.toIntOrNull() ?: 0
                num
            }
            else -> tenants.sortedBy { t -> t.name }
        }
    }

    if (showAddTenantDialog) {
        AgentAddTenantDialog(
            properties = properties,
            onDismiss = { showAddTenantDialog = false },
            onAddTenant = { name, email, phone, propId ->
                viewModel.addTenantByAgent(name, email, phone, propId)
                showAddTenantDialog = false
            }
        )
    }

    if (showAddPropertyDialog) {
        val landlords = allUsers.filter { it.role == "LANDLORD" }
        val tenants = allUsers.filter { it.role == "TENANT" }
        AgentAddPropertyDialog(
            landlords = landlords,
            tenants = tenants,
            onDismiss = { showAddPropertyDialog = false },
            onAddProperty = { name, address, landlordId, tenantId, rentAmount, propType ->
                val activeAgentId = viewModel.currentUser.value?.id ?: 1
                viewModel.createPropertyDirectly(
                    name = name,
                    address = address,
                    landlordId = landlordId,
                    agentId = activeAgentId,
                    tenantId = tenantId,
                    rentAmount = rentAmount,
                    propertyType = propType
                )
                showAddPropertyDialog = false
            }
        )
    }

    if (selectedProfileTenant != null) {
        TenantProfileDashboardDialog(
            tenant = selectedProfileTenant!!,
            properties = properties,
            payments = payments,
            viewModel = viewModel,
            onDismiss = { selectedProfileTenant = null }
        )
    }

    if (activePropertyAgentControl != null) {
        val prop = activePropertyAgentControl!!
        var outstandingText by remember { mutableStateOf(prop.outstandingRent.toString()) }
        var isUpdatedSuccess by remember { mutableStateOf(false) }
        var showAssignDropdown by remember { mutableStateOf(false) }
        var selectedType by remember (prop) { mutableStateOf(prop.propertyType) }
        var showTypeDropdown by remember { mutableStateOf(false) }
        val propertyTypes = listOf("Residential", "Commercial", "Office Space", "Warehouse")
        val tenants = allUsers.filter { it.role == "TENANT" }
        
        AlertDialog(
            onDismissRequest = { activePropertyAgentControl = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.CorporateFare, "Agent Control", tint = MaterialTheme.colorScheme.primary)
                    Text("Portfolio Asset Console", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Property: ${prop.name}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Address: ${prop.address}", fontSize = 12.sp, color = Color.Gray)
                    HorizontalDivider()
                    
                    OutlinedTextField(
                        value = outstandingText,
                        onValueChange = { outstandingText = it },
                        label = { Text("Outstanding Unpaid Balance (\$)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Property Type Classification:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showTypeDropdown = true },
                            modifier = Modifier.fillMaxWidth().testTag("agent_prop_type_dropdown"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer)
                        ) {
                            Text(selectedType)
                        }
                        DropdownMenu(
                            expanded = showTypeDropdown,
                            onDismissRequest = { showTypeDropdown = false }
                        ) {
                            propertyTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        selectedType = type
                                        showTypeDropdown = false
                                        isUpdatedSuccess = true
                                    },
                                    modifier = Modifier.testTag("agent_prop_type_item_${type.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Renting Active Occupant:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    val currentTenant = allUsers.firstOrNull { it.id == prop.tenantId }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showAssignDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text(currentTenant?.name ?: "Assign Renter Profile")
                        }
                        DropdownMenu(
                            expanded = showAssignDropdown,
                            onDismissRequest = { showAssignDropdown = false }
                        ) {
                            tenants.forEach { tenant ->
                                DropdownMenuItem(
                                    text = { Text(tenant.name) },
                                    onClick = {
                                        viewModel.assignTenantToPropertyDirect(prop.id, tenant.id)
                                        showAssignDropdown = false
                                        isUpdatedSuccess = true
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Set as Vacant / Unassigned") },
                                onClick = {
                                    viewModel.assignTenantToPropertyDirect(prop.id, 0)
                                    showAssignDropdown = false
                                    isUpdatedSuccess = true
                                }
                            )
                        }
                    }
                    
                    if (isUpdatedSuccess) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD1E7DD))
                                .padding(8.dp)
                        ) {
                            Text("✅ Success: Property controller updated values live!", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newOutstanding = outstandingText.toDoubleOrNull()
                        if (newOutstanding != null) {
                            viewModel.updatePropertyRentAndOutstanding(prop.id, prop.rentAmount, newOutstanding)
                            viewModel.updatePropertyType(prop.id, selectedType)
                            isUpdatedSuccess = true
                        }
                    }
                ) {
                    Icon(Icons.Filled.Check, "Save")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Variables")
                }
            },
            dismissButton = {
                TextButton(onClick = { activePropertyAgentControl = null }) {
                    Text("Cancel Dialog")
                }
            }
        )
    }

    var showRentCollectedLedgerDialog by remember { mutableStateOf(false) }

    if (showRentCollectedLedgerDialog) {
        val totalIncome = payments.sumOf { it.amount }
        val outstandingCollection = properties.sumOf { it.outstandingRent }
        var ledgerTab by remember { mutableStateOf("PAID") } // "PAID", "OUTSTANDING", "METRICS"
        val allUsersState by viewModel.allUsers.collectAsStateWithLifecycle()

        AlertDialog(
            onDismissRequest = { showRentCollectedLedgerDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Payments, "Collections", tint = MaterialTheme.colorScheme.primary)
                    Text("Rent Collection Ledger", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Quick stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Total Paid", fontSize = 10.sp, color = Color.Gray)
                                Text("₦${String.format(Locale.US, "%,.2f", totalIncome)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Total Left", fontSize = 10.sp, color = Color.Gray)
                                Text("₦${String.format(Locale.US, "%,.2f", outstandingCollection)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFC62828))
                            }
                        }
                    }

                    // Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("PAID" to "Who Paid", "OUTSTANDING" to "Remaining dues", "METRICS" to "Efficiency").forEach { (tabKey, tabLabel) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (ledgerTab == tabKey) Color(0xFF1E1E24) else Color.Transparent)
                                    .clickable { ledgerTab = tabKey }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabLabel,
                                    color = if (ledgerTab == tabKey) Color.White else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    if (ledgerTab == "PAID") {
                        if (payments.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                Text("No payment recordings found.", fontSize = 12.sp, color = Color.Gray)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                payments.forEach { pay ->
                                    val tenantUser = allUsersState.find { it.id == pay.tenantId }
                                    val prop = properties.find { it.id == pay.propertyId }
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = tenantUser?.name ?: "Occupied Tenant", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(text = prop?.name ?: "Unit reference", fontSize = 10.sp, color = Color.Gray)
                                                Text(text = "Ref: ${pay.reference} | ${pay.paymentMethod}", fontSize = 9.sp, color = Color.Gray)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFD1E7DD))
                                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "Paid ₦${String.format(Locale.US, "%,.2f", pay.amount)}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F5132)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (ledgerTab == "OUTSTANDING") {
                        val outstandingProps = properties.filter { it.outstandingRent > 0 }
                        if (outstandingProps.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                Text("Perfect collection rate! Cohesive 0.00 outstanding dues.", fontSize = 12.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                outstandingProps.forEach { prop ->
                                    val tenantUser = allUsersState.find { it.id == prop.tenantId }
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F5))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = tenantUser?.name ?: "Occupying Tenant", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(text = prop.name, fontSize = 10.sp, color = Color.Gray)
                                                Text(text = "Contract Rent: ₦${prop.rentAmount}", fontSize = 10.sp, color = Color.Gray)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFFDE8E8))
                                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "Left: ₦${String.format(Locale.US, "%,.2f", prop.outstandingRent)}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Red
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val totalContracted = totalIncome + outstandingCollection
                        val efficiency = if (totalContracted > 0) ((totalIncome / totalContracted) * 100).toInt() else 100
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Agency Collection Performance", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1D4ED8))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Calculated from current payments versus outstanding expected rent amounts for all units.", fontSize = 11.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Efficiency Rate:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text("$efficiency%", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFF1D4ED8))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showRentCollectedLedgerDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24))
                ) {
                    Text("Close Panel")
                }
            }
        )
    }

    when (tab) {
        "home" -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("Executive Portfolio Manager", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    Text("Overseeing assets, payment disbursals, and tenant requests.", fontSize = 13.sp, color = Color.Gray)
                }

                // High-fidelity Agent Summary Section
                item {
                    val occupiedCount = properties.count { it.tenantId > 0 }
                    val totalProps = properties.size
                    val totalRentReceived = payments.sumOf { it.amount }
                    val totalOutstanding = properties.sumOf { it.outstandingRent }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "PORTFOLIO METRICS SUMMARY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )

                        // 2x2 grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Total Properties Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("agent_metrics_props_card"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.HomeWork,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text("Properties", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "$totalProps Assets",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Units Managed Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("agent_metrics_units_card"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text("Units Managed", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "$occupiedCount Active",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Rent Collected Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { showRentCollectedLedgerDialog = true }
                                    .testTag("agent_metrics_collected_card"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFE8F5E9)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Payments,
                                                contentDescription = null,
                                                tint = Color(0xFF2E7D32),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text("Rent Collected", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "₦${String.format(Locale.US, "%,.0f", totalRentReceived)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }

                            // Outstanding Rent Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("agent_metrics_outstanding_card"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFFEBEE)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Error,
                                                contentDescription = null,
                                                tint = Color(0xFFC62828),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text("Outstanding", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "₦${String.format(Locale.US, "%,.0f", totalOutstanding)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = Color(0xFFC62828)
                                    )
                                }
                            }
                        }
                    }
                }

                // Lease Expiration Countdown & Notice triggers
                item {
                    val tenantsList = allUsers.filter { it.role == "TENANT" }
                    val activeLeaseRemindersList = tenantsList.mapNotNull { tenant ->
                        val leaseEnd = tenant.leaseEndTimestamp
                        if (leaseEnd <= 0) return@mapNotNull null
                        val remainingMs = leaseEnd - System.currentTimeMillis()
                        val remainingDays = (remainingMs / (24 * 60 * 60 * 1000L)).toInt()
                        
                        val matchedNotice = when {
                            remainingDays in 180..187 -> Pair("6 Months Notice", "A week before 6 months to lease expiration. formal renewal discussion notice needed.")
                            remainingDays in 90..97 -> Pair("3 Months Notice", "A week before 3 months lease expiration. formal intent required from tenant.")
                            remainingDays in 30..37 -> Pair("1 Month Notice", "A week before 1 month lease expiration. final vacancy or commitment needed.")
                            remainingDays in 1..14 -> Pair("7 Days Notice", "Critical final countdown window before expiration. urgent warning notice required.")
                            else -> null
                        }
                        
                        if (matchedNotice != null) {
                            Triple(tenant, matchedNotice.first, matchedNotice.second)
                        } else null
                    }
                    
                    var isExpanded by remember { mutableStateOf(true) }
                    var isSandboxExpanded by remember { mutableStateOf(false) }
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f))
                            .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isExpanded = !isExpanded },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.NotificationsActive, "Lease Alerts", tint = MaterialTheme.colorScheme.secondary)
                                Column {
                                    Text("Lease Countdown Alerts", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    if (!isExpanded) {
                                        Text(
                                            text = if (activeLeaseRemindersList.isEmpty()) "No active critical alerts" else "${activeLeaseRemindersList.size} critical triggers active",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Toggle alert section",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        
                        if (isExpanded) {
                            if (activeLeaseRemindersList.isEmpty()) {
                                Text(
                                    "No active critical lease notice triggers right now. All tenant tenancies are stable. Expand the Simulator Sandbox below to force mock dates and trigger alerts instantly!",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            } else {
                                activeLeaseRemindersList.forEach { (tenant, title, actionDesc) ->
                                    var noticeSentSuccess by remember { mutableStateOf(false) }
                                    val leaseDaysLeft = remember(tenant.leaseEndTimestamp) { ((tenant.leaseEndTimestamp - System.currentTimeMillis()) / (24 * 60 * 60 * 1000L)).toInt() }
                                    
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("agent_lease_reminder_alert_${tenant.name.replace(" ", "_")}")
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                                    Text(
                                                        text = "EXPIRY ALERT: $title",
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onErrorContainer
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(MaterialTheme.colorScheme.error)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("$leaseDaysLeft Days Left", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Tenant: ${tenant.name} (${tenant.email})\n$actionDesc",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            
                                            if (noticeSentSuccess) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF0F5132), modifier = Modifier.size(14.dp))
                                                    Text("Notice transmitted to ${tenant.name}'s active alerts feed!", color = Color(0xFF0F5132), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                Button(
                                                    onClick = {
                                                        viewModel.sendLeaseRenewalNotice(
                                                            tenantId = tenant.id,
                                                            title = "Urgent Lease Renewal: $title Required",
                                                            message = "Dear ${tenant.name}. This is a formal rent notice regarding your tenancy expiring in approximately $leaseDaysLeft Days. Please contact management immediately to complete your $title steps."
                                                        )
                                                        noticeSentSuccess = true
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier.fillMaxWidth().testTag("send_lease_notice_btn")
                                                ) {
                                                    Icon(Icons.Filled.Send, null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Send $title Notice to Tenant", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            
                            HorizontalDivider(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                            
                            // Simulation buttons to easily demo the feature!
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isSandboxExpanded = !isSandboxExpanded },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("🛠️ Rent Lease Simulator Sandbox", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                }
                                Icon(
                                    imageVector = if (isSandboxExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = "Toggle sandbox buttons",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            
                            if (isSandboxExpanded) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val tenantAlex = tenantsList.firstOrNull { it.name.contains("Alex") }
                                    val tenantSarah = tenantsList.firstOrNull { it.name.contains("Sarah") }
                                    
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if (tenantAlex != null) {
                                                    val t6MonthsVal = System.currentTimeMillis() + 184 * 24 * 60 * 60 * 1000L
                                                    viewModel.updateTenantLeaseTimestamp(tenantAlex.id, t6MonthsVal)
                                                }
                                            }
                                            .testTag("sim_6_months_btn"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("6 Mo Alert", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("Alex (184d)", fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                    
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if (tenantSarah != null) {
                                                    val t3MonthsVal = System.currentTimeMillis() + 93 * 24 * 60 * 60 * 1000L
                                                    viewModel.updateTenantLeaseTimestamp(tenantSarah.id, t3MonthsVal)
                                                }
                                            }
                                            .testTag("sim_3_months_btn"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("3 Mo Alert", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("Sarah (93d)", fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                    
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if (tenantAlex != null) {
                                                    val t1MonthVal = System.currentTimeMillis() + 34 * 24 * 60 * 60 * 1000L
                                                    viewModel.updateTenantLeaseTimestamp(tenantAlex.id, t1MonthVal)
                                                }
                                            }
                                            .testTag("sim_1_month_btn"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("1 Mo Alert", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("Alex (34d)", fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                    
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if (tenantSarah != null) {
                                                    val t7DaysVal = System.currentTimeMillis() + 10 * 24 * 60 * 60 * 1000L
                                                    viewModel.updateTenantLeaseTimestamp(tenantSarah.id, t7DaysVal)
                                                }
                                            }
                                            .testTag("sim_7_days_btn"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("7d Alert", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("Sarah (10d)", fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // High-level financial cards
                item {
                    val totalRentReceived = payments.sumOf { it.amount }
                    val pendingDisbursal = payments.filter { !it.isDisbursed }.sumOf { it.amount }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showRentCollectedLedgerDialog = true }
                                .testTag("agent_rent_collected_card"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Icon(Icons.Filled.CheckCircle, "Collected", tint = Color.White)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Rent Collected", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                                Text("₦${String.format(Locale.US, "%,.2f", totalRentReceived)}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showRentCollectedLedgerDialog = true }
                                .testTag("agent_pending_payout_card"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Icon(Icons.Filled.PendingActions, "Held", tint = Color.White)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Awaiting Owner Pay", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                                Text("₦${String.format(Locale.US, "%,.2f", pendingDisbursal)}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                            }
                        }
                    }
                }

                // Send Demand Notice section (Real-time Prompt Generator)
                item {
                    var showBreakdownSection by remember { mutableStateOf(false) }
                    var selectedTenantForDemand by remember { mutableStateOf<Pair<User, Property>?>(null) }
                    
                    // Dialog for sending outstanding balance rent demand messages
                    selectedTenantForDemand?.let { (tenant, prop) ->
                        var customMessageText by remember(tenant, prop) {
                            mutableStateOf("Dear ${tenant.name}, you have an outstanding rent balance of \$${prop.outstandingRent} for ${prop.name}. Kindly settle this amount at your earliest convenience.")
                        }
                        var isNoticeSendingSuccess by remember { mutableStateOf(false) }
                        
                        AlertDialog(
                            onDismissRequest = { selectedTenantForDemand = null },
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Campaign, "Demand", tint = MaterialTheme.colorScheme.error)
                                    Text("Demand Dues: ${tenant.name}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                            },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Sending payment demand for the outstanding balance of \$${prop.outstandingRent}.", fontSize = 13.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = customMessageText,
                                        onValueChange = { customMessageText = it },
                                        label = { Text("Custom message to tenant") },
                                        modifier = Modifier.fillMaxWidth().testTag("unpaid_demand_msg_field"),
                                        minLines = 3
                                    )
                                    if (isNoticeSendingSuccess) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFD1E7DD))
                                                .padding(8.dp)
                                        ) {
                                            Text("✔️ Demand notice and chat message delivered to tenant!", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        // 1. Send the formal Rent Demand Alert (Notice table)
                                        viewModel.sendRentDemand(
                                            tenantId = tenant.id,
                                            propertyId = prop.id,
                                            amount = prop.outstandingRent,
                                            message = customMessageText
                                        )
                                        // 2. Clear outstanding balance notification inside chat text
                                        viewModel.sendDirectChatMessage(
                                            receiverId = tenant.id,
                                            messageText = "[RENT DEMAND NOTICE] You have an outstanding rent balance of \$${prop.outstandingRent} for unit ${prop.name}.\nMessage: $customMessageText"
                                        )
                                        isNoticeSendingSuccess = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.testTag("send_dues_demand_confirm_btn")
                                ) {
                                    Icon(Icons.Filled.Send, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Transmit Demand")
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { selectedTenantForDemand = null },
                                    modifier = Modifier.testTag("send_dues_demand_dismiss_btn")
                                ) {
                                    Text("Close")
                                }
                            }
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("rent_breakdown_section_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showBreakdownSection = !showBreakdownSection },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.QueryStats, null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text("Rent Collection & Outstanding Dues Breakdown", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text("Click to view individual payments & unpaid tenant balances", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                Icon(
                                    imageVector = if (showBreakdownSection) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = "Expand Breakdown Details",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            if (showBreakdownSection) {
                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(14.dp))
                                
                                // Sub-heading 1: Rent Collected breakdown
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Payments, null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                    Text("Who Paid (Rents Collected Breakdown)", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                if (payments.isEmpty()) {
                                    Text("No rents collected yet.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(start = 24.dp))
                                } else {
                                    payments.forEach { pay ->
                                        val tenant = allUsers.firstOrNull { it.id == pay.tenantId }
                                        val matchedProperty = properties.firstOrNull { it.id == pay.propertyId }
                                        
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("collected_payment_item_${pay.id}"),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(tenant?.name ?: "Unknown Tenant", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text(matchedProperty?.name ?: "Unknown Property", fontSize = 11.sp, color = Color.Gray)
                                                    Text("Ref: ${pay.reference} • ${pay.paymentMethod}", fontSize = 10.sp, color = Color.Gray)
                                                    val formattedVal = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(pay.timestamp))
                                                    Text("Paid on: $formattedVal", fontSize = 9.sp, color = Color.LightGray)
                                                }
                                                Text(
                                                    text = "+\$${pay.amount}",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.sp,
                                                    color = Color(0xFF10B981)
                                                )
                                            }
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                // Sub-heading 2: Outstanding balances
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.PendingActions, null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                    Text("Outstanding Tenant Balances", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                val propsUnpaid = properties.filter { it.tenantId > 0 && it.outstandingRent > 0.0 }
                                if (propsUnpaid.isEmpty()) {
                                    Text("All active tenants have paid rent in full!", fontSize = 12.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 24.dp))
                                } else {
                                    propsUnpaid.forEach { prop ->
                                        val tenant = allUsers.firstOrNull { it.id == prop.tenantId }
                                        if (tenant != null) {
                                            Card(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("unpaid_ledger_item_${tenant.name.replace(" ", "_")}"),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(tenant.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                            Text(prop.name, fontSize = 11.sp, color = Color.Gray)
                                                            Text("Contract Rent: \$${prop.rentAmount}", fontSize = 11.sp, color = Color.Gray)
                                                        }
                                                        Column(horizontalAlignment = Alignment.End) {
                                                            Text("Outstanding Due", fontSize = 10.sp, color = Color.Gray)
                                                            Text(
                                                                text = "\$${prop.outstandingRent}",
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 15.sp,
                                                                color = Color(0xFFDC3545)
                                                            )
                                                        }
                                                    }
                                                    
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    
                                                    Button(
                                                        onClick = {
                                                            selectedTenantForDemand = Pair(tenant, prop)
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        shape = RoundedCornerShape(8.dp),
                                                        modifier = Modifier.fillMaxWidth().testTag("demand_unpaid_rent_btn_${tenant.name.replace(" ", "_")}")
                                                    ) {
                                                        Icon(Icons.Filled.Campaign, null, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Demand Outstanding Rent Message", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Send Demand Notice section (Real-time Prompt Generator)
                item {
                    RentDemandCentreCard(viewModel = viewModel, properties = properties)
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { propertiesCollapsed = !propertiesCollapsed }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("agent_toggle_properties_collapse")
                        ) {
                            Text(
                                text = "Coordinated Real Estate Holdings (${properties.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (propertiesCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                contentDescription = if (propertiesCollapsed) "Expand properties" else "Collapse properties",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = { showAddPropertyDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("agent_add_property_btn")
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Property", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (!propertiesCollapsed) {
                    items(properties) { prop ->
                        val tenant = allUsers.firstOrNull { it.id == prop.tenantId }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activePropertyAgentControl = prop },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(prop.address, fontSize = 13.sp, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = prop.propertyType ?: "Residential",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (prop.tenantId > 0) Color(0xFFE2E8F0) else Color(0xFFFFE3E3)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (prop.tenantId > 0) "Occupied" else "Vacant",
                                            color = if (prop.tenantId > 0) Color.DarkGray else Color.Red,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Verified Renter", fontSize = 11.sp, color = Color.Gray)
                                        Text(tenant?.name ?: "No active renter", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Unpaid balance due", fontSize = 11.sp, color = Color.Gray)
                                        Text("₦${prop.outstandingRent}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (prop.outstandingRent > 0) Color.Red else Color.Green)
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Tenants Directory Section
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { tenantsCollapsed = !tenantsCollapsed }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("agent_toggle_tenants_collapse")
                        ) {
                            Text(
                                text = "Managed Tenants Directory (${allUsers.filter { it.role == "TENANT" }.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (tenantsCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                contentDescription = if (tenantsCollapsed) "Expand tenants" else "Collapse tenants",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = { showAddTenantDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("add_tenant_btn")
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Tenant", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (!tenantsCollapsed) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sort Directory:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            
                            FilterChip(
                                selected = tenantSortOrder == "RENT",
                                onClick = { tenantSortOrder = "RENT" },
                                label = { Text("Rent Amount", fontSize = 11.sp) },
                                leadingIcon = if (tenantSortOrder == "RENT") {
                                    { Icon(Icons.Filled.ArrowDownward, null, modifier = Modifier.size(12.dp)) }
                                } else null,
                                modifier = Modifier.testTag("sort_tenants_rent")
                            )
                            
                            FilterChip(
                                selected = tenantSortOrder == "MONTH",
                                onClick = { tenantSortOrder = "MONTH" },
                                label = { Text("Duration/Period", fontSize = 11.sp) },
                                leadingIcon = if (tenantSortOrder == "MONTH") {
                                    { Icon(Icons.Filled.ArrowDownward, null, modifier = Modifier.size(12.dp)) }
                                } else null,
                                modifier = Modifier.testTag("sort_tenants_month")
                            )
                            
                            FilterChip(
                                selected = tenantSortOrder == "NAME",
                                onClick = { tenantSortOrder = "NAME" },
                                label = { Text("Alphabetical", fontSize = 11.sp) },
                                modifier = Modifier.testTag("sort_tenants_name")
                            )
                        }
                    }
                    item {
                        val tenants = allUsers.filter { it.role == "TENANT" }
                        var droplistExpanded by remember { mutableStateOf(false) }
                        
                        if (tenants.isNotEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { droplistExpanded = true }
                                        .testTag("tenant_droplist_selector"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(
                                                imageVector = Icons.Filled.Search, 
                                                contentDescription = null, 
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text("Quick-Access Tenant Selector", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                                Text("Click to open droplist", fontSize = 11.sp, color = Color.Gray)
                                            }
                                        }
                                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Open selector", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                
                                DropdownMenu(
                                    expanded = droplistExpanded,
                                    onDismissRequest = { droplistExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                ) {
                                    tenants.forEach { t ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            t.name.firstOrNull()?.uppercase() ?: "T",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                    Column {
                                                        Text(t.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text(t.email, fontSize = 11.sp, color = Color.Gray)
                                                    }
                                                }
                                            },
                                            onClick = {
                                                droplistExpanded = false
                                                selectedProfileTenant = t
                                            },
                                            modifier = Modifier.testTag("droplist_tenant_option_${t.name.replace(" ", "_")}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (sortedTenants.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("No registered tenants found.", color = Color.Gray, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        items(sortedTenants) { tenant ->
                            val rentedProp = properties.firstOrNull { it.tenantId == tenant.id }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedProfileTenant = tenant }
                                    .testTag("tenant_card_${tenant.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = tenant.name.firstOrNull()?.uppercase() ?: "T",
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                            Column {
                                                Text(tenant.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text(tenant.email, fontSize = 12.sp, color = Color.Gray)
                                                Text(tenant.phoneNumber, fontSize = 12.sp, color = Color.Gray)
                                            }
                                        }
                                        
                                        // Remove Tenant button
                                        IconButton(
                                            onClick = { viewModel.deleteTenant(tenant.id) },
                                            modifier = Modifier
                                                .testTag("delete_tenant_btn_${tenant.id}")
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Remove Tenant",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Renting Unit:", fontSize = 12.sp, color = Color.Gray)
                                        Text(
                                            text = rentedProp?.name ?: "No assigned property",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = if (rentedProp != null) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info, 
                                            contentDescription = null, 
                                            tint = MaterialTheme.colorScheme.primary, 
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Click to view full tenant dashboard & rent history", 
                                            fontSize = 11.sp, 
                                            color = MaterialTheme.colorScheme.primary, 
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Registered Landlords Directory Section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { landlordsCollapsed = !landlordsCollapsed }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("agent_toggle_landlords_collapse"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Registered Landlords Directory (${allUsers.filter { it.role == "LANDLORD" }.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Icon(
                            imageVector = if (landlordsCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                            contentDescription = if (landlordsCollapsed) "Expand landlords" else "Collapse landlords",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (!landlordsCollapsed) {
                    val landlords = allUsers.filter { it.role == "LANDLORD" }
                    if (landlords.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("No registered landlords found.", color = Color.Gray, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        items(landlords) { landlord ->
                            val ownedProps = properties.filter { it.landlordId == landlord.id }
                            val isExpanded = expandedLandlords.contains(landlord.id)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        expandedLandlords = if (isExpanded) {
                                            expandedLandlords - landlord.id
                                        } else {
                                            expandedLandlords + landlord.id
                                        }
                                    }
                                    .testTag("landlord_directory_card_${landlord.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = landlord.name.firstOrNull()?.uppercase() ?: "L",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(landlord.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(landlord.email, fontSize = 12.sp, color = Color.Gray)
                                            Text(landlord.phoneNumber, fontSize = 12.sp, color = Color.Gray)
                                        }
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = if (isExpanded) "Collapse properties" else "Expand properties",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Registered Properties:", fontSize = 12.sp, color = Color.Gray)
                                        Text(
                                            text = if (ownedProps.isNotEmpty()) "${ownedProps.size} Unit(s)" else "No properties assigned",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = if (ownedProps.isNotEmpty()) MaterialTheme.colorScheme.secondary else Color.Gray
                                        )
                                    }

                                    if (isExpanded) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = "PORTFOLIO PROPERTIES & TENANTS",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (ownedProps.isEmpty()) {
                                            Text(
                                                text = "No properties currently managed for this landlord.",
                                                fontSize = 12.sp,
                                                color = Color.Gray,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )
                                        } else {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                ownedProps.forEach { prop ->
                                                    val tenantObj = allUsers.firstOrNull { it.id == prop.tenantId && it.role == "TENANT" }
                                                    Card(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .border(
                                                                1.dp,
                                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                                RoundedCornerShape(8.dp)
                                                            ),
                                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Column(modifier = Modifier.padding(10.dp)) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Column {
                                                                    Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                                    Text(prop.address, fontSize = 11.sp, color = Color.Gray)
                                                                }
                                                                Box(
                                                                    modifier = Modifier
                                                                        .clip(RoundedCornerShape(6.dp))
                                                                        .background(
                                                                            if (prop.tenantId > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                                                                        )
                                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text(
                                                                        text = if (prop.tenantId > 0) "Occupied" else "Vacant",
                                                                        fontSize = 9.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (prop.tenantId > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                                                    )
                                                                }
                                                            }

                                                            Spacer(modifier = Modifier.height(8.dp))
                                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                                            Spacer(modifier = Modifier.height(8.dp))

                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween
                                                            ) {
                                                                Column {
                                                                    Text("Contract Rent", fontSize = 10.sp, color = Color.Gray)
                                                                    Text("₦${prop.rentAmount}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                                }
                                                                Column(horizontalAlignment = Alignment.End) {
                                                                    Text("Outstanding", fontSize = 10.sp, color = Color.Gray)
                                                                    Text(
                                                                        text = "₦${prop.outstandingRent}",
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = 12.sp,
                                                                        color = if (prop.outstandingRent > 0) Color.Red else Color.Gray
                                                                    )
                                                                }
                                                            }

                                                            Spacer(modifier = Modifier.height(6.dp))

                                                            // Tenant occupant details
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .clip(RoundedCornerShape(6.dp))
                                                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                                                                    .padding(8.dp)
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Filled.Person,
                                                                        contentDescription = null,
                                                                        tint = if (tenantObj != null) MaterialTheme.colorScheme.primary else Color.Gray,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                    Column {
                                                                        Text(
                                                                            text = tenantObj?.let { "Tenant: ${it.name}" } ?: "No Tenant Occupant",
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            fontSize = 11.sp,
                                                                            color = if (tenantObj != null) MaterialTheme.colorScheme.onSurface else Color.Gray
                                                                        )
                                                                        if (tenantObj != null) {
                                                                            Text(
                                                                                text = "Email: ${tenantObj.email} | Phone: ${tenantObj.phoneNumber}",
                                                                                fontSize = 9.sp,
                                                                                color = Color.Gray
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        "complaints" -> {
            AgentComplaintsManagement(viewModel = viewModel, complaints = complaints)
        }
        "payments" -> {
            AgentPaymentsDisbursals(viewModel = viewModel, payments = payments)
        }
        "chat" -> {
            ChatWindow(viewModel = viewModel)
        }
        "chat_perms" -> {
            AgentChatPermissionsScreen(viewModel = viewModel, users = allUsers)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentAddTenantDialog(
    properties: List<Property>,
    onDismiss: () -> Unit,
    onAddTenant: (String, String, String, Int?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedPropertyId by remember { mutableStateOf<Int?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val vacantProperties = properties.filter { it.tenantId <= 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add New Tenant", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (error.isNotEmpty()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth().testTag("add_tenant_name_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth().testTag("add_tenant_email_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("add_tenant_phone_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Assign Property (Optional):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    val currentSelectedPropName = if (selectedPropertyId == null) {
                        "Unassigned (None)"
                    } else {
                        vacantProperties.firstOrNull { it.id == selectedPropertyId }?.name ?: "Selected Unit"
                    }

                    OutlinedButton(
                        onClick = { dropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth().testTag("add_tenant_property_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(currentSelectedPropName)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = "Select Property")
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Unassigned (None)") },
                            onClick = {
                                selectedPropertyId = null
                                dropdownExpanded = false
                            },
                            modifier = Modifier.testTag("property_item_unassigned")
                        )
                        vacantProperties.forEach { prop ->
                            DropdownMenuItem(
                                text = { Text(prop.name) },
                                onClick = {
                                    selectedPropertyId = prop.id
                                    dropdownExpanded = false
                                },
                                modifier = Modifier.testTag("property_item_${prop.id}")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || email.isBlank() || phone.isBlank()) {
                        error = "Please fill in all details."
                    } else {
                        onAddTenant(name, email, phone, selectedPropertyId)
                    }
                },
                modifier = Modifier.testTag("add_tenant_confirm_btn")
            ) {
                Text("Add Tenant")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("add_tenant_cancel_btn")
            ) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentAddPropertyDialog(
    landlords: List<User>,
    tenants: List<User>,
    onDismiss: () -> Unit,
    onAddProperty: (name: String, address: String, landlordId: Int, tenantId: Int, rentAmount: Double, propertyType: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var rentAmountStr by remember { mutableStateOf("") }
    var selectedLandlordId by remember { mutableStateOf<Int?>(null) }
    var selectedTenantId by remember { mutableStateOf<Int?>(null) }
    var propertyType by remember { mutableStateOf("Residential") }
    
    var landlordDropdownExpanded by remember { mutableStateOf(false) }
    var tenantDropdownExpanded by remember { mutableStateOf(false) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }
    
    var error by remember { mutableStateOf("") }
    
    val propertyTypes = listOf("Residential", "Commercial", "Office Space", "Warehouse")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.HomeWork, null, tint = MaterialTheme.colorScheme.primary)
                Text("Add New Property Asset", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (error.isNotEmpty()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Property Name / Title") },
                    placeholder = { Text("e.g. Lekki Heights Unit A") },
                    modifier = Modifier.fillMaxWidth().testTag("add_prop_name_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Full Physical Address") },
                    placeholder = { Text("e.g. 15 Ola Street, Lagos") },
                    modifier = Modifier.fillMaxWidth().testTag("add_prop_address_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = rentAmountStr,
                    onValueChange = { rentAmountStr = it },
                    label = { Text("Rent Amount (₦ Naira / Year)") },
                    placeholder = { Text("e.g. 3500000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("add_prop_rent_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Property Type Dropdown
                Text("Property Type:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { typeDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth().testTag("add_prop_type_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(propertyType)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, null)
                    }
                    DropdownMenu(expanded = typeDropdownExpanded, onDismissRequest = { typeDropdownExpanded = false }) {
                        propertyTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    propertyType = type
                                    typeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Landlord Dropdown
                Text("Assign Creator Landlord (Owner):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(modifier = Modifier.fillMaxWidth()) {
                    val landlordName = if (selectedLandlordId == null) "Select Owner Landlord" else landlords.find { it.id == selectedLandlordId }?.name ?: "Unknown"
                    OutlinedButton(
                        onClick = { landlordDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth().testTag("add_prop_landlord_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(landlordName)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, null)
                    }
                    DropdownMenu(expanded = landlordDropdownExpanded, onDismissRequest = { landlordDropdownExpanded = false }) {
                        landlords.forEach { l ->
                            DropdownMenuItem(
                                text = { Text("${l.name} (${l.email})") },
                                onClick = {
                                    selectedLandlordId = l.id
                                    landlordDropdownExpanded = false
                                },
                                modifier = Modifier.testTag("add_prop_landlord_item_${l.id}")
                            )
                        }
                    }
                }

                // Tenant Dropdown
                Text("Assign Active Tenant (Occupant):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(modifier = Modifier.fillMaxWidth()) {
                    val tenantName = if (selectedTenantId == null) "Vacant / Unassigned" else tenants.find { it.id == selectedTenantId }?.name ?: "Vacant"
                    OutlinedButton(
                        onClick = { tenantDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth().testTag("add_prop_tenant_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(tenantName)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, null)
                    }
                    DropdownMenu(expanded = tenantDropdownExpanded, onDismissRequest = { tenantDropdownExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Vacant / Unassigned") },
                            onClick = {
                                selectedTenantId = null
                                tenantDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("add_prop_tenant_item_vacant")
                        )
                        tenants.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = {
                                    selectedTenantId = t.id
                                    tenantDropdownExpanded = false
                                },
                                modifier = Modifier.testTag("add_prop_tenant_item_${t.id}")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || address.isBlank() || rentAmountStr.isBlank()) {
                        error = "Please fill in all general property information."
                    } else if (selectedLandlordId == null) {
                        error = "A property must be assigned to an Owner Landlord."
                    } else {
                        val amt = rentAmountStr.toDoubleOrNull()
                        if (amt == null || amt <= 0.0) {
                            error = "Please enter a valid numeric Rent Amount (> 0)."
                        } else {
                            onAddProperty(name, address, selectedLandlordId!!, selectedTenantId ?: 0, amt, propertyType)
                        }
                    }
                },
                modifier = Modifier.testTag("add_prop_confirm_save_btn")
            ) {
                Text("Deploy Property")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("add_prop_cancel_btn")
            ) {
                Text("Cancel")
            }
        }
    )
}

// Rent Demand Card Prompt Generator for the Agent
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentDemandCentreCard(viewModel: PropertyViewModel, properties: List<Property>) {
    var selectedPropId by remember { mutableStateOf(properties.firstOrNull()?.id ?: 0) }
    var demandAmount by remember { mutableStateOf("1450") }
    var customMessage by remember { mutableStateOf("May Rent is now past due. Please pay to avoid convenience penalties.") }

    var expandedDropdown by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Campaign, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Tenant Rent Demand Broadcaster", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        if (!isExpanded) {
                            Text("Broadcasting active payments demands prompts", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Toggle broadcaster form",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))

                if (properties.isEmpty()) {
                    Text("No properties configured to broadcast demands.")
                } else {
                    val currentSelProp = properties.firstOrNull { it.id == selectedPropId } ?: properties.first()
                    
                    // Simulated select dropdown mapping
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expandedDropdown = true },
                            modifier = Modifier.fillMaxWidth().testTag("select_property_demand_btn")
                        ) {
                            Text("Target: ${currentSelProp.name}", maxLines = 1)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, null)
                        }
                        
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
                            properties.filter { it.tenantId > 0 }.forEach { prop ->
                                DropdownMenuItem(
                                    text = { Text(prop.name) },
                                    onClick = {
                                        selectedPropId = prop.id
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = demandAmount,
                        onValueChange = { demandAmount = it },
                        label = { Text("Exact Rent Sum requested ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("demand_amount_field"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = customMessage,
                        onValueChange = { customMessage = it },
                        label = { Text("Instruction Message") },
                        modifier = Modifier.fillMaxWidth().testTag("demand_msg_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val amt = demandAmount.toDoubleOrNull() ?: 0.0
                            if (selectedPropId > 0 && amt > 0.0) {
                                val destTenantId = currentSelProp.tenantId
                                viewModel.sendRentDemand(destTenantId, selectedPropId, amt, customMessage)
                                // Prompt feedback
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("send_demand_btn")
                    ) {
                        Icon(Icons.Filled.ForwardToInbox, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Broadcast Demand Notice Prompt", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------------------------------
// AGENT COMPLAINTS CONTROL
// --------------------------------------------------------------------------------------------------
@Composable
fun AgentComplaintsManagement(viewModel: PropertyViewModel, complaints: List<Complaint>) {
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allProperties by viewModel.allProperties.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var messageTenantTarget by remember { mutableStateOf<Complaint?>(null) }

    // Helpers to parse priority and slot out of formatted description
    fun getComplaintPriority(desc: String): String {
        return when {
            desc.contains("[Priority: High]") -> "High"
            desc.contains("[Priority: Low]") -> "Low"
            else -> "Medium"
        }
    }

    fun getComplaintSlot(desc: String): String {
        return when {
            desc.contains("[Slot: Morning]") -> "Morning (8 AM - 12 PM)"
            desc.contains("[Slot: Afternoon]") -> "Afternoon (12 PM - 4 PM)"
            desc.contains("[Slot: Evening]") -> "Evening (4 PM - 8 PM)"
            else -> "Any time"
        }
    }

    fun getCleanDescription(desc: String): String {
        return desc
            .replace("[Priority: High]", "")
            .replace("[Priority: Medium]", "")
            .replace("[Priority: Low]", "")
            .replace("[Slot: Morning]", "")
            .replace("[Slot: Afternoon]", "")
            .replace("[Slot: Evening]", "")
            .trim()
    }

    // Filtered list
    val processedComplaints = remember(complaints, selectedStatusFilter, searchQuery) {
        complaints.filter { comp ->
            val matchesStatus = if (selectedStatusFilter == "All") true
                else comp.status.equals(selectedStatusFilter, ignoreCase = true)
            
            val matchesSearch = if (searchQuery.isEmpty()) true
                else comp.title.contains(searchQuery, ignoreCase = true) ||
                     comp.description.contains(searchQuery, ignoreCase = true)
            
            matchesStatus && matchesSearch
        }
    }

    // Summary statistics counts
    val pendingCount = complaints.count { it.status == "PENDING" }
    val progressCount = complaints.count { it.status == "IN_PROGRESS" }
    val resolvedCount = complaints.count { it.status == "RESOLVED" }

    // Dialog for sending direct message to tenant of selected ticket
    if (messageTenantTarget != null) {
        val target = messageTenantTarget!!
        val tenantUser = allUsers.firstOrNull { it.id == target.tenantId }
        var chatText by remember { mutableStateOf("") }
        var sendSuccess by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { messageTenantTarget = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Chat, "Message", tint = MaterialTheme.colorScheme.primary)
                    Text("Message Tenant: ${tenantUser?.name ?: "User"}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Directly message the tenant to coordinate dispatch schedules, technician appointments, or diagnostic questions.", fontSize = 12.sp, color = Color.Gray)
                    OutlinedTextField(
                        value = chatText,
                        onValueChange = { chatText = it },
                        label = { Text("Your update message to tenant") },
                        placeholder = { Text("e.g. Hi! Plumber dispatched. Will arrive Tues 9AM.") },
                        modifier = Modifier.fillMaxWidth().testTag("agent_direct_chat_msg_field"),
                        minLines = 3
                    )
                    if (sendSuccess) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD1E7DD))
                                .padding(8.dp)
                        ) {
                            Text("✔️ Msg sent to tenant chat stream!", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (chatText.isNotEmpty()) {
                            viewModel.sendDirectChatMessage(
                                receiverId = target.tenantId,
                                messageText = "[MAINTENANCE #TKT-${target.id} UPDATE] $chatText"
                            )
                            sendSuccess = true
                            chatText = ""
                        }
                    },
                    modifier = Modifier.testTag("send_agent_direct_chat_confirm_btn")
                ) {
                    Icon(Icons.Filled.Send, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Message")
                }
            },
            dismissButton = {
                TextButton(onClick = { messageTenantTarget = null }) {
                    Text("Close")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Text("Facility Complaints Dashboard", fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
        Text("Modify ticket progress, track repair stages, and coordinate logistics.", fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(14.dp))

        // Metrics Summary Panel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("PENDING REVIEW", pendingCount, Color(0xFFDC3545)),
                Triple("UNDER REPAIR", progressCount, Color(0xFFF1C40F)),
                Triple("RESOLVED/CLOSED", resolvedCount, Color(0xFF2ECC71))
            ).forEach { (lbl, cnt, col) ->
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, col.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(lbl, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.Gray, maxLines = 1)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$cnt", fontSize = 18.sp, fontWeight = FontWeight.Black, color = col)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by ticket title, details...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Clear, null, modifier = Modifier.size(18.dp))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("agent_complaint_search_field"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Category Status Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tab:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            listOf("All", "Pending", "In_Progress", "Resolved").forEach { option ->
                val isSelected = if (option == "In_Progress") selectedStatusFilter == "IN_PROGRESS" else selectedStatusFilter.equals(option, ignoreCase = true)
                ElevatedFilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedStatusFilter = if (option == "In_Progress") "IN_PROGRESS" else option.uppercase()
                    },
                    label = { Text(option.replace("_", " "), fontSize = 11.sp) },
                    modifier = Modifier.testTag("agent_filter_$option")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (processedComplaints.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Construction, null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No matching maintenance tickets found.", color = Color.Gray, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(processedComplaints) { complaint ->
                    val tenant = allUsers.firstOrNull { it.id == complaint.tenantId }
                    val property = allProperties.firstOrNull { it.id == complaint.propertyId }
                    
                    val ticketPriority = getComplaintPriority(complaint.description)
                    val ticketSlot = getComplaintSlot(complaint.description)
                    val ticketCleanDesc = getCleanDescription(complaint.description)

                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().testTag("agent_complaint_item_${complaint.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            when (complaint.status) {
                                "PENDING" -> Color(0xFFDC3545).copy(alpha = 0.3f)
                                "IN_PROGRESS" -> Color(0xFFF1C40F).copy(alpha = 0.3f)
                                else -> Color(0xFF2ECC71).copy(alpha = 0.3f)
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Header: Category Icon + Title + Priority/Status Tags
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = when (complaint.category) {
                                            "Plumbing" -> Icons.Filled.WaterDamage
                                            "Electrical" -> Icons.Filled.ElectricalServices
                                            "Structural" -> Icons.Filled.Foundation
                                            else -> Icons.Filled.Construction
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = complaint.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1
                                    )
                                }
                                
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    // Priority Badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (ticketPriority) {
                                                    "High" -> Color(0xFFFCE8E6)
                                                    "Low" -> MaterialTheme.colorScheme.primaryContainer
                                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = ticketPriority,
                                            color = when (ticketPriority) {
                                                "High" -> Color(0xFFC5221F)
                                                "Low" -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.secondary
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }

                                    // Status Badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (complaint.status) {
                                                    "PENDING" -> Color(0xFFFCE8E6)
                                                    "IN_PROGRESS" -> Color(0xFFFEF3D6)
                                                    else -> Color(0xFFE6F4EA)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = complaint.status,
                                            color = when (complaint.status) {
                                                "PENDING" -> Color(0xFFC5221F)
                                                "IN_PROGRESS" -> Color(0xFFB06000)
                                                else -> Color(0xFF137333)
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))

                            // Details
                            Text(
                                text = ticketCleanDesc,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                            
                            Spacer(modifier = Modifier.height(10.dp))

                            // Contextual location & user metadata
                            Row(
                                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)).padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Logged by:", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text(tenant?.name ?: "Unknown (#${complaint.tenantId})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Unit Address / Prop:", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text(property?.name ?: "Unknown Property", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Appointment Slot: $ticketSlot",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Logged: " + SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(complaint.timestamp)),
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Stepper quick updates & coordinate tools
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    val workflowStates = listOf("PENDING", "IN_PROGRESS", "RESOLVED")
                                    workflowStates.forEach { step ->
                                        OutlinedButton(
                                            onClick = { viewModel.updateComplaintStatus(complaint.id, step) },
                                            modifier = Modifier.weight(1f).testTag("fix_status_${complaint.id}_$step"),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = if (complaint.status == step) {
                                                    when (step) {
                                                        "PENDING" -> Color(0xFFFCE8E6)
                                                        "IN_PROGRESS" -> Color(0xFFFEF3D6)
                                                        else -> Color(0xFFE6F4EA)
                                                    }
                                                } else Color.Transparent
                                            ),
                                            border = BorderStroke(
                                                1.dp, 
                                                if (complaint.status == step) {
                                                    when (step) {
                                                        "PENDING" -> Color(0xFFC5221F)
                                                        "IN_PROGRESS" -> Color(0xFFB06000)
                                                        else -> Color(0xFF137333)
                                                    }
                                                } else MeterialColorBorder(step)
                                            ),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = when (step) {
                                                    "IN_PROGRESS" -> "In Progress"
                                                    else -> step.lowercase().replaceFirstChar { it.uppercase() }
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (complaint.status == step) {
                                                    when (step) {
                                                        "PENDING" -> Color(0xFFC5221F)
                                                        "IN_PROGRESS" -> Color(0xFFB06000)
                                                        else -> Color(0xFF137333)
                                                    }
                                                } else Color.DarkGray
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Quick direct message coordinates bubble
                                FilledIconButton(
                                    onClick = { messageTenantTarget = complaint },
                                    modifier = Modifier.size(32.dp).testTag("coordinate_tenant_btn_${complaint.id}"),
                                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Chat,
                                        contentDescription = "Coordinate Direct Message",
                                        modifier = Modifier.size(16.dp),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Composable helper for outline border
@Composable
private fun MeterialColorBorder(step: String): Color {
    return MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
}

// --------------------------------------------------------------------------------------------------
// AGENT BILLINGS & DISBURSEMENT CONTROL
// --------------------------------------------------------------------------------------------------
@Composable
fun AgentPaymentsDisbursals(viewModel: PropertyViewModel, payments: List<Payment>) {
    var activeSubTab by remember { mutableStateOf("disbursals") } // "disbursals" or "fees"
    val allProperties by viewModel.allProperties.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Financial Operations Console", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        Text("Configure management commissions, calculate payouts, and disburse yields.", fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        // M3 Segmented Buttons or simple Custom Tab Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ElevatedFilterChip(
                selected = activeSubTab == "disbursals",
                onClick = { activeSubTab = "disbursals" },
                label = { Text("Payouts", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Filled.AccountBalanceWallet, null, modifier = Modifier.size(14.dp)) },
                modifier = Modifier.weight(1f).testTag("tab_sub_disbursals")
            )
            ElevatedFilterChip(
                selected = activeSubTab == "fees",
                onClick = { activeSubTab = "fees" },
                label = { Text("Fees %", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Filled.Percent, null, modifier = Modifier.size(14.dp)) },
                modifier = Modifier.weight(1f).testTag("tab_sub_fees")
            )
            ElevatedFilterChip(
                selected = activeSubTab == "trends",
                onClick = { activeSubTab = "trends" },
                label = { Text("Trends", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Filled.TrendingUp, null, modifier = Modifier.size(14.dp)) },
                modifier = Modifier.weight(1f).testTag("tab_sub_trends")
            )
        }

        if (activeSubTab == "disbursals") {
            // Owner Payouts view
            if (payments.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No captured payment references in this cycle.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Let's add a button to "Disburse All" in a header
                    val undisbursedPayments = payments.filter { !it.isDisbursed }
                    if (undisbursedPayments.isNotEmpty()) {
                        item {
                            Button(
                                onClick = { viewModel.disburseAllPaymentsToLandlordDirect(undisbursedPayments) },
                                modifier = Modifier.fillMaxWidth().testTag("disburse_all_payments_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Filled.Output, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Disburse All Pending (${undisbursedPayments.size} Payments)")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    items(payments) { pay ->
                        val prop = allProperties.firstOrNull { it.id == pay.propertyId }
                        val tenant = allUsers.firstOrNull { it.id == pay.tenantId }
                        val currentPercentage = prop?.managementFeePercentage ?: 0.0
                        val calculatedFee = pay.amount * (currentPercentage / 100.0)
                        val remainingDisbursable = pay.amount - calculatedFee

                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("fee_payment_card_${pay.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = prop?.name ?: "Property ID #${pay.propertyId}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Tenant: ${tenant?.name ?: "System Tenant"} • Paid via ${pay.paymentMethod}",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    if (pay.isDisbursed) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFD1E7DD))
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("DISBURSED", color = Color(0xFF0F5132), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                        }
                                    } else {
                                        Button(
                                            onClick = { viewModel.disburseRentToLandlord(pay.id, remainingDisbursable) },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                            modifier = Modifier.testTag("disburse_payment_${pay.id}")
                                        ) {
                                            Icon(Icons.Filled.Output, null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Disburse $[%.2f]".format(Locale.US, remainingDisbursable), fontSize = 12.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(12.dp))

                                // Detailed breakdown of disbursement
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Gross Rent Received:", fontSize = 13.sp, color = Color.Gray)
                                    Text("$%.2f".format(Locale.US, pay.amount), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Management Fee (${"%.1f".format(Locale.US, currentPercentage)}%):", fontSize = 13.sp, color = Color.Gray)
                                    Text("-$%.2f".format(Locale.US, calculatedFee), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Landlord Payout (Net):", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "$%.2f".format(Locale.US, if (pay.isDisbursed) pay.pushedToLandlordAmount else remainingDisbursable),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = if (pay.isDisbursed) Color(0xFF0F5132) else MaterialTheme.colorScheme.secondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Settled: " + SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(pay.timestamp)),
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        } else if (activeSubTab == "fees") {
            // Commissions Setup view
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Percent, "Percentage config", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Configure individual property management fees. Rent payments disbursed will automatically deduct this fee percentage.",
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(allProperties) { prop ->
                    var feePercentStr by remember(prop.managementFeePercentage) { mutableStateOf(prop.managementFeePercentage.toString()) }
                    val currentFeePercentage = feePercentStr.toDoubleOrNull() ?: 0.0
                    val calculatedCommissions = prop.rentAmount * (currentFeePercentage / 100.0)
                    val calculatedLandlordPayout = prop.rentAmount - calculatedCommissions

                    var isSavedSuccess by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("fee_config_card_${prop.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(prop.address, fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = feePercentStr,
                                    onValueChange = {
                                        feePercentStr = it
                                        isSavedSuccess = false
                                    },
                                    label = { Text("Fee Percentage (%)") },
                                    modifier = Modifier.weight(1.5f).testTag("fee_pct_field_${prop.id}"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )

                                Button(
                                    onClick = {
                                        val doubleVal = feePercentStr.toDoubleOrNull() ?: 0.0
                                        viewModel.updatePropertyManagementFee(prop.id, doubleVal)
                                        isSavedSuccess = true
                                    },
                                    modifier = Modifier.weight(1f).testTag("save_fee_pct_${prop.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Apply", fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // High-Fidelity automatic calculated preview
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("Calculated Outlook (Based on Full Rent of $%.2f)".format(Locale.US, prop.rentAmount), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Commission Earned (Agent Fee):", fontSize = 11.sp, color = Color.Gray)
                                        Text("$%.2f".format(Locale.US, calculatedCommissions), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Net Disbursable to Landlord:", fontSize = 11.sp, color = Color.Gray)
                                        Text("$%.2f".format(Locale.US, calculatedLandlordPayout), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }

                            if (isSavedSuccess) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("✓ Commission set to ${feePercentStr}% successfully!", color = Color(0xFF0F5132), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else if (activeSubTab == "trends") {
            // Render beautiful Recharts-like visualization!
            val cal = Calendar.getInstance()
            val monthsList = listOf(
                "Jan" to 1,
                "Feb" to 2,
                "Mar" to 3,
                "Apr" to 4,
                "May" to 5,
                "Jun" to 6
            )
            val monthsTrend = monthsList.map { (name, monthNum) ->
                val paymentsInMonth = payments.filter { pay ->
                    cal.timeInMillis = pay.timestamp
                    val pMonth = cal.get(Calendar.MONTH) + 1
                    val pYear = cal.get(Calendar.YEAR)
                    pMonth == monthNum && pYear == 2026
                }
                
                val realIncome = paymentsInMonth.sumOf { it.amount }
                val realFees = paymentsInMonth.sumOf { pay ->
                    val prop = allProperties.firstOrNull { it.id == pay.propertyId }
                    val feePct = prop?.managementFeePercentage ?: 0.0
                    pay.amount * (feePct / 100.0)
                }

                val defaultIncome = when (name) {
                    "Jan" -> 4650.0
                    "Feb" -> 4650.0
                    "Mar" -> 6100.0
                    "Apr" -> 6100.0
                    "May" -> 7550.0
                    "Jun" -> 7550.0
                    else -> 5000.0
                }
                
                val defaultFeePct = 8.5
                val defaultFees = defaultIncome * (defaultFeePct / 100.0)

                val finalIncome = if (realIncome > 0) realIncome else defaultIncome
                val finalFees = if (realFees > 0) realFees else (if (realIncome > 0) realIncome * 0.1 else defaultFees)

                MonthTrend(
                    monthName = name,
                    totalIncome = finalIncome,
                    totalFees = finalFees
                )
            }

            AgentRechartsTrendVisualizer(monthsTrend = monthsTrend)
        }
    }
}

// --------------------------------------------------------------------------------------------------
// RECHARTS-LIKE TRENDS VISUALIZATION (JETPACK COMPOSE HIGH-FIDELITY IMPLEMENTATION)
// --------------------------------------------------------------------------------------------------
data class MonthTrend(
    val monthName: String,
    val totalIncome: Double,
    val totalFees: Double
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AgentRechartsTrendVisualizer(monthsTrend: List<MonthTrend>) {
    var selectedMonthIndex by remember { mutableStateOf<Int?>(5) } // default highlight June

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("agent_canvas_trends_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "6-Month Revenue Analysis",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Visualizing gross property rentals vs. agent commission metrics",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Icon(
                    imageVector = Icons.Filled.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recharts-style Legend with rounded visual hints
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF3F51B5))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gross Rent ($)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF00BFA5))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Commission ($)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interaction hints
            Text(
                text = "💡 Tap on any point to highlight or inspect the breakdown of monthly performance.",
                style = TextStyle(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Drawing Canvas!
            val primaryColor = Color(0xFF3F51B5)
            val secondaryColor = Color(0xFF00BFA5)
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)

            val maxVal = maxOf(monthsTrend.maxOf { it.totalIncome }, 1000.0) * 1.15

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("trends_recharts_canvas")
                        .pointerInput(monthsTrend) {
                            detectTapGestures { offset ->
                                val w = size.width
                                val paddingX = 40f
                                val colWidth = (w - 2 * paddingX) / 5f
                                val index = ((offset.x - paddingX + colWidth / 2f) / colWidth).toInt().coerceIn(0, 5)
                                selectedMonthIndex = index
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val paddingX = 40f
                    val paddingBottom = 40f
                    val paddingTop = 30f

                    val chartWidth = w - 2 * paddingX
                    val chartHeight = h - paddingBottom - paddingTop

                    // 1. Draw Grid lines and Y labels (4 divisions)
                    val divisions = 4
                    for (i in 0..divisions) {
                        val fraction = i.toFloat() / divisions
                        val y = h - paddingBottom - fraction * chartHeight
                        
                        // horizontal gridline
                        drawLine(
                            color = gridColor,
                            start = Offset(paddingX, y),
                            end = Offset(w - paddingX, y),
                            strokeWidth = 1f
                        )
                    }

                    // 2. Draw X Labels (Months) and find point coordinates
                    val incomePoints = mutableListOf<Offset>()
                    val feePoints = mutableListOf<Offset>()

                    for (i in monthsTrend.indices) {
                        val mData = monthsTrend[i]
                        val x = paddingX + i * (chartWidth / 5f)

                        // Store point offsets
                        val yIncome = h - paddingBottom - ((mData.totalIncome / maxVal) * chartHeight).toFloat()
                        val yFee = h - paddingBottom - ((mData.totalFees / maxVal) * chartHeight).toFloat()

                        incomePoints.add(Offset(x, yIncome))
                        feePoints.add(Offset(x, yFee))
                    }

                    // 3. Draw Area & Line for Rental Income (Primary)
                    if (incomePoints.isNotEmpty()) {
                        val incomeAreaPath = Path().apply {
                            moveTo(incomePoints.first().x, h - paddingBottom)
                            for (point in incomePoints) {
                                lineTo(point.x, point.y)
                            }
                            lineTo(incomePoints.last().x, h - paddingBottom)
                            close()
                        }

                        // Gradient brush
                        drawPath(
                            path = incomeAreaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(primaryColor.copy(alpha = 0.25f), primaryColor.copy(alpha = 0.0f)),
                                startY = paddingTop,
                                endY = h - paddingBottom
                            )
                        )

                        // Path Line
                        val incomeLinePath = Path().apply {
                            moveTo(incomePoints.first().x, incomePoints.first().y)
                            for (i in 1 until incomePoints.size) {
                                lineTo(incomePoints[i].x, incomePoints[i].y)
                            }
                        }
                        drawPath(
                            path = incomeLinePath,
                            color = primaryColor,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // 4. Draw Area & Line for Management Fee (Secondary)
                    if (feePoints.isNotEmpty()) {
                        val feeAreaPath = Path().apply {
                            moveTo(feePoints.first().x, h - paddingBottom)
                            for (point in feePoints) {
                                lineTo(point.x, point.y)
                            }
                            lineTo(feePoints.last().x, h - paddingBottom)
                            close()
                        }

                        drawPath(
                            path = feeAreaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(secondaryColor.copy(alpha = 0.35f), secondaryColor.copy(alpha = 0.0f)),
                                startY = paddingTop,
                                endY = h - paddingBottom
                            )
                        )

                        val feeLinePath = Path().apply {
                            moveTo(feePoints.first().x, feePoints.first().y)
                            for (i in 1 until feePoints.size) {
                                lineTo(feePoints[i].x, feePoints[i].y)
                            }
                        }
                        drawPath(
                            path = feeLinePath,
                            color = secondaryColor,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // 5. Draw interactive highlight line and node circles
                    for (i in monthsTrend.indices) {
                        val x = paddingX + i * (chartWidth / 5f)
                        val mData = monthsTrend[i]

                        val isHighlighted = selectedMonthIndex == i

                        // If highlighted show vertical indicator line
                        if (isHighlighted) {
                            drawLine(
                                color = primaryColor.copy(alpha = 0.4f),
                                start = Offset(x, paddingTop),
                                end = Offset(x, h - paddingBottom),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }

                        // Circles for nodes
                        drawCircle(
                            color = primaryColor,
                            radius = if (isHighlighted) 6.dp.toPx() else 4.dp.toPx(),
                            center = incomePoints[i]
                        )
                        drawCircle(
                            color = Color.White,
                            radius = if (isHighlighted) 3.dp.toPx() else 2.dp.toPx(),
                            center = incomePoints[i]
                        )

                        drawCircle(
                            color = secondaryColor,
                            radius = if (isHighlighted) 6.dp.toPx() else 4.dp.toPx(),
                            center = feePoints[i]
                        )
                        drawCircle(
                            color = Color.White,
                            radius = if (isHighlighted) 3.dp.toPx() else 2.dp.toPx(),
                            center = feePoints[i]
                        )
                    }
                }
            }

            // X-Axis labels below Canvas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                monthsTrend.forEachIndexed { idx, m ->
                    val isHighlighted = selectedMonthIndex == idx
                    Text(
                        text = m.monthName,
                        fontSize = 11.sp,
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                        color = if (isHighlighted) primaryColor else Color.Gray,
                        modifier = Modifier.testTag("trend_xaxis_lbl_${m.monthName.lowercase(Locale.US)}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dynamic detail section
            val activeIndex = selectedMonthIndex ?: 5 // Default to current month or Jun
            val detail = monthsTrend[activeIndex]
            val netDisbursable = detail.totalIncome - detail.totalFees
            val feePercentage = if (detail.totalIncome > 0) (detail.totalFees / detail.totalIncome) * 100 else 0.0

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${detail.monthName} 2026 Breakdown Insights",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Index Status: ACTIVE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Gross Rental Income Collected:", fontSize = 12.sp, color = Color.Gray)
                        Text("$%.2f".format(Locale.US, detail.totalIncome), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Deducted Management Commission (${"%.1f".format(Locale.US, feePercentage)}%):", fontSize = 12.sp, color = Color.Gray)
                        Text("-$%.2f".format(Locale.US, detail.totalFees), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net Remaining Disbursed To Landlord:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("$%.2f".format(Locale.US, netDisbursable), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = secondaryColor)
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------------------------------
// AGENT CHAT RIGHTS RULES MANAGEMENT
// --------------------------------------------------------------------------------------------------
@Composable
fun AgentChatPermissionsScreen(viewModel: PropertyViewModel, users: List<User>) {
    val tenants = users.filter { it.role == "TENANT" }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Communications Management", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Toggle instantaneous chat permissions for active tenant renters.", fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        if (tenants.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tenants registered to configure permission keys.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tenants) { tenant ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tenant.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(tenant.email, fontSize = 12.sp, color = Color.Gray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (tenant.isChatEnabled) GreenActive else Color.Red)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (tenant.isChatEnabled) "Renting & Chat Permitted" else "Chat Terminated by Head Office",
                                        fontSize = 11.sp,
                                        color = if (tenant.isChatEnabled) Color.DarkGray else Color.Red
                                    )
                                }
                            }
                            
                            Switch(
                                checked = tenant.isChatEnabled,
                                onCheckedChange = { viewModel.setTenantChatPermission(tenant.id, it) },
                                modifier = Modifier.testTag("toggle_chat_permission_${tenant.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantProfileDashboardDialog(
    tenant: User,
    properties: List<Property>,
    payments: List<Payment>,
    viewModel: PropertyViewModel,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf("profile") } // "profile" or "history"
    
    // States for Editing
    var name by remember(tenant) { mutableStateOf(tenant.name) }
    var email by remember(tenant) { mutableStateOf(tenant.email) }
    var phone by remember(tenant) { mutableStateOf(tenant.phoneNumber) }
    var gender by remember(tenant) { mutableStateOf(tenant.gender) }
    var workAddress by remember(tenant) { mutableStateOf(tenant.workAddress) }
    var tenancyPeriod by remember(tenant) { mutableStateOf(tenant.tenancyPeriod) }
    var amountPaidPeriodStr by remember(tenant) { mutableStateOf(tenant.amountPaidPeriod.toString()) }
    
    var showSaveSuccess by remember { mutableStateOf(false) }
    
    // Find unit rented by this tenant
    val rentedProp = properties.firstOrNull { it.tenantId == tenant.id }
    // Payments made by this tenant
    val tenantPayments = payments.filter { it.tenantId == tenant.id }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = androidx.compose.ui.Modifier
            .fillMaxWidth(0.95f)
            .padding(vertical = 16.dp)
            .testTag("tenant_dashboard_dialog"),
        content = {
            Surface(
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Header Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tenant.name.firstOrNull()?.uppercase() ?: "T",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column {
                                Text(
                                    text = tenant.name,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Renter Profile Dashboard",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_tenant_dashboard")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Dashboard")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Segmented Capsule Switch / Tab selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (activeTab == "profile") MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { activeTab = "profile" }
                                .padding(vertical = 8.dp)
                                .testTag("tab_profile_details"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Overview & Edit",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (activeTab == "profile") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (activeTab == "history") MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { activeTab = "history" }
                                .padding(vertical = 8.dp)
                                .testTag("tab_rent_history"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Rent History & Status",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (activeTab == "history") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Scrollable Area
                    Box(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                        if (activeTab == "profile") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (showSaveSuccess) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                        modifier = Modifier.fillMaxWidth().testTag("save_success_banner")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Tenant profile updated successfully!",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }

                                Text("Modify Registration Details", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)

                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Tenant Name") },
                                    leadingIcon = { Icon(Icons.Filled.Person, null) },
                                    modifier = Modifier.fillMaxWidth().testTag("edit_tenant_name"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        label = { Text("Email Address") },
                                        modifier = Modifier.weight(1.1f).testTag("edit_tenant_email"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        textStyle = TextStyle(fontSize = 13.sp)
                                    )
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = { Text("Phone") },
                                        modifier = Modifier.weight(0.9f).testTag("edit_tenant_phone"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        textStyle = TextStyle(fontSize = 13.sp)
                                    )
                                }

                                Text("Add / Edit Tenant Personal Data", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)

                                // Gender Selection Segment
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("Gender:", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.4f))
                                    Row(
                                        modifier = Modifier.weight(1.6f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("Male", "Female", "Other").forEach { g ->
                                            val isSelected = gender.equals(g, ignoreCase = true)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                    )
                                                    .border(
                                                        1.dp, 
                                                        if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray, 
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable { gender = g }
                                                    .padding(vertical = 8.dp)
                                                    .testTag("gender_option_$g"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(g, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = workAddress,
                                    onValueChange = { workAddress = it },
                                    label = { Text("Work Address / Workplace") },
                                    leadingIcon = { Icon(Icons.Filled.Work, null) },
                                    modifier = Modifier.fillMaxWidth().testTag("edit_tenant_work"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = tenancyPeriod,
                                        onValueChange = { tenancyPeriod = it },
                                        label = { Text("Tenancy Period") },
                                        leadingIcon = { Icon(Icons.Filled.DateRange, null) },
                                        modifier = Modifier.weight(1f).testTag("edit_tenant_period"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        textStyle = TextStyle(fontSize = 13.sp)
                                    )

                                    OutlinedTextField(
                                        value = amountPaidPeriodStr,
                                        onValueChange = { amountPaidPeriodStr = it },
                                        label = { Text("Rent Paid in Period") },
                                        leadingIcon = { Icon(Icons.Filled.Home, null) },
                                        modifier = Modifier.weight(1f).testTag("edit_tenant_amount_paid"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        textStyle = TextStyle(fontSize = 13.sp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        viewModel.updateTenantDetails(
                                            tenantId = tenant.id,
                                            name = name,
                                            email = email,
                                            phone = phone,
                                            gender = gender,
                                            workAddress = workAddress,
                                            tenancyPeriod = tenancyPeriod,
                                            amountPaidPeriod = amountPaidPeriodStr.toDoubleOrNull() ?: 0.0
                                        )
                                        showSaveSuccess = true
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("save_tenant_profile_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Save, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Profile Changes", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // "history" tab
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Rental Unit Card Overview
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Leased Residence", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                Text(rentedProp?.name ?: "No leased unit assigned yet", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (rentedProp != null) MaterialTheme.colorScheme.secondaryContainer else Color.LightGray)
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (rentedProp != null) "Active Lease" else "Vacant",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (rentedProp != null) MaterialTheme.colorScheme.onSecondaryContainer else Color.DarkGray
                                                )
                                            }
                                        }

                                        if (rentedProp != null) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(rentedProp.address, fontSize = 12.sp, color = Color.Gray)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            HorizontalDivider()
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text("Contracted monthly rent", fontSize = 11.sp, color = Color.Gray)
                                                    Text("$${rentedProp.rentAmount}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text("Outstanding Rent due", fontSize = 11.sp, color = Color.Gray)
                                                    Text(
                                                        text = "$${rentedProp.outstandingRent}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = if (rentedProp.outstandingRent > 0) Color.Red else Color(0xFF10B981)
                                                    )
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Assign an apartment package to this profile from properties block.", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                }

                                // Term metrics
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Tenancy Term", fontSize = 11.sp, color = Color.Gray)
                                            Text(tenancyPeriod.ifEmpty { "12 Months" }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }

                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Period Amount Paid", fontSize = 11.sp, color = Color.Gray)
                                            Text("$${amountPaidPeriodStr.toDoubleOrNull() ?: 0.0}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF10B981))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Rent Payments Ledger & History (${tenantPayments.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                                if (tenantPayments.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Filled.ReceiptLong, null, modifier = Modifier.size(36.dp), tint = Color.LightGray)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("No recorded transaction histories", fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                } else {
                                    tenantPayments.forEach { pay ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle, 
                                                        contentDescription = null, 
                                                        tint = Color(0xFF10B981),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Column {
                                                        Text("Rent Settlement", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text("Ref: ${pay.reference}", fontSize = 11.sp, color = Color.Gray)
                                                    }
                                                }
                                                
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text("+$${pay.amount}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF10B981))
                                                    Text(
                                                        text = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(pay.timestamp)), 
                                                        fontSize = 11.sp, 
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().testTag("tenant_dashboard_dismiss_btn")
                    ) {
                        Text("Dismiss Dashboard View")
                    }
                }
            }
        }
    )
}

val GreenActive = Color(0xFF10B981)

// --------------------------------------------------------------------------------------------------
// LANDLORD PORTAL
// --------------------------------------------------------------------------------------------------
@Composable
fun LandlordDashboard(
    tab: String,
    viewModel: PropertyViewModel,
    properties: List<Property>,
    complaints: List<Complaint>,
    payments: List<Payment>,
    notices: List<Notice>
) {
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    var showFinancialLedger by remember { mutableStateOf(false) }
    var activePropertySelector by remember { mutableStateOf<Property?>(null) }

    if (showFinancialLedger) {
        val totalIncome = payments.filter { it.isDisbursed }.sumOf { it.amount }
        val outstandingCollection = properties.sumOf { it.outstandingRent }
        val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
        var isWiredSuccess by remember { mutableStateOf(false) }
        var ledgerTab by remember { mutableStateOf("METRICS") } // "METRICS", "PAID", "OUTSTANDING"

        // Metrics calculations
        val totalContracted = totalIncome + outstandingCollection
        val collectionEfficiency = if (totalContracted > 0) ((totalIncome / totalContracted) * 100).toInt() else 100
        val occupiedUnitsCount = properties.filter { it.tenantId > 0 }.size
        val avgRentPerUnit = if (occupiedUnitsCount > 0) totalContracted / occupiedUnitsCount else 0.0

        AlertDialog(
            onDismissRequest = { showFinancialLedger = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AccountBalanceWallet, "Wallet", tint = MaterialTheme.colorScheme.primary)
                    Text("General Rent Collected & Portfolio Metrics", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Custom tab switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("METRICS" to "Metrics", "PAID" to "Paid (LEDGER)", "OUTSTANDING" to "Outstanding").forEach { (tabKey, tabLabel) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (ledgerTab == tabKey) Color(0xFF1E1E24) else Color.Transparent)
                                    .clickable { ledgerTab = tabKey }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabLabel,
                                    color = if (ledgerTab == tabKey) Color.White else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    if (ledgerTab == "METRICS") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Portfolio Billing Cycle: Current Calendar Month", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                            
                            // Highlight Metric: Collection Efficiency Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Rent Collection Efficiency", fontSize = 12.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Percentage of contracted leases collected successfully this cycle.", fontSize = 10.sp, color = Color.Gray)
                                    }
                                    Text(
                                        text = "$collectionEfficiency%",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1D4ED8)
                                    )
                                }
                            }

                            Text("Disbursed Balance: ₦${String.format(Locale.US, "%,.2f", totalIncome)}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                            Text("Unpaid Air / Held Tenant Escrow: ₦${String.format(Locale.US, "%,.2f", outstandingCollection)}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                            
                            HorizontalDivider()
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Gross Contracted Rent Yield", fontSize = 12.sp, color = Color.Gray)
                                Text("₦${String.format(Locale.US, "%,.2f", totalContracted)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Average Expected Rental Price", fontSize = 12.sp, color = Color.Gray)
                                Text("₦${String.format(Locale.US, "%,.2f", avgRentPerUnit)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Operational Management Retainer (4.5%)", fontSize = 12.sp, color = Color.Gray)
                                Text("₦${String.format(Locale.US, "%,.2f", totalContracted * 0.045)}", fontSize = 12.sp, color = Color.DarkGray)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Direct Tax Deductions", fontSize = 12.sp, color = Color.Gray)
                                Text("₦0.00 (Tax Free Zone)", fontSize = 12.sp, color = Color.DarkGray)
                            }
                            
                            HorizontalDivider()
                            Text("This control panel routes compiled rent tokens safely to your registered banking institution.", fontSize = 11.sp, color = Color.Gray)
                            
                            if (isWiredSuccess) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFD1E7DD))
                                        .padding(8.dp)
                                ) {
                                    Text("💸 Simulated bank transfer initiated successfully! ₦${String.format(Locale.US, "%,.2f", totalIncome)} is routed to your registered bank account via NIBSS Instantly.", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    } else if (ledgerTab == "PAID") {
                        // People that paid
                        val paidPayments = payments.filter { it.isDisbursed }
                        if (paidPayments.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                Text("No payment recordings in this billing cycle.", fontSize = 12.sp, color = Color.Gray)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                paidPayments.forEach { pay ->
                                    val tenantUser = allUsers.find { it.id == pay.tenantId }
                                    val prop = properties.find { it.id == pay.propertyId }
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(text = tenantUser?.name ?: "Occupied Tenant", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(text = prop?.name ?: "Unit occupant reference", fontSize = 10.sp, color = Color.Gray)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFD1E7DD))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Paid ₦${String.format(Locale.US, "%,.2f", pay.amount)}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F5132)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // People outstanding
                        val outstandingProps = properties.filter { it.outstandingRent > 0 }
                        if (outstandingProps.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                Text("Excellent! All occupant accounts have fully cleared their rentals.", fontSize = 12.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.Bold)
                            }
                        } else {
                            var simulatedResetAlert by remember { mutableStateOf("") }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (simulatedResetAlert.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFFF3CD))
                                            .padding(8.dp)
                                    ) {
                                        Text(simulatedResetAlert, fontSize = 11.sp, color = Color(0xFF664D03), fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                outstandingProps.forEach { prop ->
                                    val tenantUser = allUsers.find { it.id == prop.tenantId }
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F5))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = tenantUser?.name ?: "Occupying Tenant", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(text = prop.name, fontSize = 10.sp, color = Color.Gray)
                                                Text(
                                                    text = "Outstanding: ₦${String.format(Locale.US, "%,.2f", prop.outstandingRent)}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Red
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    simulatedResetAlert = "Dispatched SMS & Email payment demands to ${tenantUser?.name ?: "tenant"} (${tenantUser?.phoneNumber ?: "+2348000"}): Please clear your outstanding balance of ₦${prop.outstandingRent}."
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text("Demand Payment", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (ledgerTab == "METRICS") {
                    Button(
                        onClick = { isWiredSuccess = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AccountBalance, "Wire")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Settle Funds (₦) to Local Bank", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinancialLedger = false }) {
                    Text("Close Console")
                }
            }
        )
    }

    if (activePropertySelector != null) {
        val prop = activePropertySelector!!
        var newRentText by remember { mutableStateOf(prop.rentAmount.toString()) }
        var isUpdatedSuccess by remember { mutableStateOf(false) }
        
        AlertDialog(
            onDismissRequest = { activePropertySelector = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.HomeWork, "Property", tint = MaterialTheme.colorScheme.primary)
                    Text("Tenancy Profile & Rent Ledger", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                val tenant = allUsers.find { it.id == prop.tenantId }
                val propPayments = payments.filter { it.propertyId == prop.id }
                val totalPaid = propPayments.filter { it.status == "SUCCESS" }.sumOf { it.amount }
                val remainingOutstanding = prop.outstandingRent

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Manage tenancy pricing, inspect records, and track outstanding rent balances.", fontSize = 12.sp, color = Color.Gray)
                    
                    // Property info
                    Column {
                        Text("Property Name:", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Text("Address: ${prop.address}", fontSize = 12.sp, color = Color.DarkGray)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Occupant profile details
                    Column {
                        Text("OCCUPANT TENANT PROFILE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        if (tenant != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth().testTag("landlord_property_tenant_profile_card"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(tenant.name.firstOrNull()?.uppercase() ?: "T", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                    Column {
                                        Text(tenant.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Email: ${tenant.email}", fontSize = 11.sp, color = Color.Gray)
                                        Text("Phone: ${tenant.phoneNumber}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        } else {
                            Text("This property is currently vacant with no active tenant occupant assigned.", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Lease Breakdown & collected rent
                    Column {
                        Text("LEASE BILLING SUMMARY", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Rent Expected", fontSize = 11.sp, color = Color.Gray)
                                Text("₦${prop.rentAmount}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Column {
                                Text("Tenant Paid", fontSize = 11.sp, color = Color.Gray)
                                Text("₦$totalPaid", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF10B981))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Outstanding", fontSize = 11.sp, color = Color.Gray)
                                Text("₦$remainingOutstanding", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (remainingOutstanding > 0) Color(0xFFC0392B) else Color.Gray)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Historic direct payments list
                    Column {
                        Text("PAYMENTS LEDGER (${propPayments.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (propPayments.isEmpty()) {
                            Text("No payment transactions recorded for this asset yet.", fontSize = 12.sp, color = Color.Gray)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                propPayments.forEach { pay ->
                                    val tenantName = allUsers.find { it.id == pay.tenantId }?.name ?: "Tenant occupant"
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(tenantName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text(pay.reference, fontSize = 10.sp, color = Color.Gray)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text("₦${pay.amount}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF10B981))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(if (pay.status == "SUCCESS") Color(0xFFD1E7DD) else Color(0xFFFFF3CD))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(pay.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (pay.status == "SUCCESS") Color(0xFF0F5132) else Color(0xFF856404))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Base pricing adjustments
                    Column {
                        Text("CONTRACT BASE RENT PRICING", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = newRentText,
                            onValueChange = { newRentText = it },
                            label = { Text("Base Monthly Rent (₦)") },
                            modifier = Modifier.fillMaxWidth().testTag("landlord_pricing_text_field"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    if (isUpdatedSuccess) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD1E7DD))
                                .padding(8.dp)
                        ) {
                            Text("✅ Success: Base rent value updated permanently!", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rentDouble = newRentText.toDoubleOrNull()
                        if (rentDouble != null) {
                            viewModel.updatePropertyRentAndOutstanding(prop.id, rentDouble, prop.outstandingRent)
                            isUpdatedSuccess = true
                        }
                    }
                ) {
                    Icon(Icons.Filled.Save, "Save")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save New Price")
                }
            },
            dismissButton = {
                TextButton(onClick = { activePropertySelector = null }) {
                    Text("Close")
                }
            }
        )
    }

    when (tab) {
        "home" -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("Executive Landlord Control", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    Text("Monitor your assets, dished balances, and direct notifications.", fontSize = 13.sp, color = Color.Gray)
                }

                // Financial Overview Panels (Geometric Balance: Financial Summary Section)
                item {
                    val totalIncome = payments.filter { it.isDisbursed }.sumOf { it.amount }
                    val outstandingCollection = properties.sumOf { it.outstandingRent }
                    val totalSum = totalIncome + outstandingCollection
                    val pctIncome = if (totalSum > 0) (totalIncome / totalSum).toFloat() else 0.75f
                    val pctOutstanding = 1f - pctIncome

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showFinancialLedger = true }
                            .testTag("landlord_financial_summary"),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = "Financial Summary",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "₦${String.format(Locale.US, "%,.2f", totalIncome)}",
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Segmented balance progress bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            ) {
                                if (pctIncome > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(pctIncome)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                                if (pctOutstanding > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(pctOutstanding)
                                            .background(MaterialTheme.colorScheme.secondary)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Legend
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        text = "Rent Collected (${(pctIncome * 100).toInt()}%)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary)
                                    )
                                    Text(
                                        text = "Outstanding / Pend (${(pctOutstanding * 100).toInt()}%)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Your Property Holdings (${properties.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                items(properties) { prop ->
                    val tenantUser = allUsers.find { it.id == prop.tenantId }
                    val totalPaid = payments.filter { it.propertyId == prop.id && it.status == "SUCCESS" }.sumOf { it.amount }
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { activePropertySelector = prop }
                            .testTag("landlord_property_card_${prop.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Surface(
                                    color = if (prop.tenantId > 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (prop.tenantId > 0) "Occupied" else "Vacant",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (prop.tenantId > 0) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            Text(prop.address, fontSize = 13.sp, color = Color.Gray)
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            // Tenant occupant look-up
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Person, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                Text(
                                    text = if (tenantUser != null) "Tenant occupant: ${tenantUser.name}" else "Unoccupied",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (tenantUser != null) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Financial details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Contract Rent", fontSize = 11.sp, color = Color.Gray)
                                    Text("₦${prop.rentAmount}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column {
                                    Text("Paid by Tenant", fontSize = 11.sp, color = Color.Gray)
                                    Text("₦$totalPaid", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF10B981))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Outstanding Bal", fontSize = 11.sp, color = Color.Gray)
                                    Text(
                                        text = "₦${prop.outstandingRent}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (prop.outstandingRent > 0) Color(0xFFC0392B) else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        "finance" -> {
            LandlordFinancialReport(payments = payments, properties = properties)
        }
        "notices" -> {
            LandlordNoticesScreen(viewModel = viewModel, notices = notices)
        }
    }
}

// --------------------------------------------------------------------------------------------------
// LANDLORD DRAWN FINANCIAL CHART & ANNUAL REPORTS
// --------------------------------------------------------------------------------------------------
@Composable
fun LandlordFinancialReport(payments: List<Payment>, properties: List<Property>) {
    val totalPaidByTenants = payments.sumOf { it.amount }
    val totalDisbursedToLandlord = payments.sumOf { it.pushedToLandlordAmount }
    var disbursementLogsExpanded by remember { mutableStateOf(false) }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Revenue & Cash Flow Reports", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("Compare absolute Tenant payouts against disbursements received.", fontSize = 13.sp, color = Color.Gray)
        }

        // Draw side-by-side Revenue bars onto a custom Compose Canvas
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Funds Flow Chart (Real vs Disbursed)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Simple Bar Chart Drawing
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        val stroke = MaterialTheme.colorScheme.outline
                        val sapphireColor = MaterialTheme.colorScheme.primary
                        val emeraldColor = MaterialTheme.colorScheme.secondary
                        
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            
                            // Draw baseline
                            drawLine(
                                color = stroke,
                                start = Offset(0f, h - 20f),
                                end = Offset(w, h - 20f),
                                strokeWidth = 2f
                            )
                            
                            // Normalize values
                            val maxVal = maxOf(totalPaidByTenants, totalDisbursedToLandlord, 1000.0)
                            val barMaxHeight = h - 60f
                            
                            val tenantBarHeight = ((totalPaidByTenants / maxVal) * barMaxHeight).toFloat()
                            val disbursedBarHeight = ((totalDisbursedToLandlord / maxVal) * barMaxHeight).toFloat()
                            
                            // Tenant Collected Bar
                            drawRect(
                                color = sapphireColor,
                                topLeft = Offset(w * 0.2f, h - 20f - tenantBarHeight),
                                size = Size(w * 0.22f, tenantBarHeight)
                            )
                            
                            // Disbursed Bar
                            drawRect(
                                color = emeraldColor,
                                topLeft = Offset(w * 0.55f, h - 20f - disbursedBarHeight),
                                size = Size(w * 0.22f, disbursedBarHeight)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.primary))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rent Collected ($${String.format(Locale.US, "%.2f", totalPaidByTenants)})", fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.secondary))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Disbursed ($${String.format(Locale.US, "%.2f", totalDisbursedToLandlord)})", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Executive Annual Liquidity", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Gross Contract Value", fontSize = 13.sp)
                        Text("$${properties.sumOf { it.rentAmount * 12 }} / yr", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Collected Liquidity Efficiency", fontSize = 13.sp)
                        val ratio = if (totalPaidByTenants > 0) (totalDisbursedToLandlord / totalPaidByTenants) * 100 else 0.0
                        Text("%.1f".format(Locale.US, ratio) + "%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().clickable { disbursementLogsExpanded = !disbursementLogsExpanded }.testTag("toggle_disbursement_logs_btn"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Detailed Disbursement Logs", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = "Itemized payouts showing management fee deductions and final landlord yields.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Icon(
                        imageVector = if (disbursementLogsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Toggle logs toggle",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (disbursementLogsExpanded) {
            if (payments.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No disbursement entries recorded for your properties.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                items(payments) { pay ->
                    val prop = properties.firstOrNull { it.id == pay.propertyId }
                    val feePct = prop?.managementFeePercentage ?: 0.0
                    val calculatedFee = pay.amount * (feePct / 100.0)
                    val netRemaining = pay.amount - calculatedFee

                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("landlord_payout_item_${pay.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(prop?.name ?: "Property Unit", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("Ref: ${pay.reference}", fontSize = 11.sp, color = Color.Gray)
                                }

                                if (pay.isDisbursed) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFD1E7DD))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("RECEIVED", color = Color(0xFF0F5132), fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFFF3CD))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("HELD BY AGENT", color = Color(0xFF664D03), fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tenant Rent Amount Paid:", fontSize = 12.sp, color = Color.Gray)
                                Text("$%.2f".format(Locale.US, pay.amount), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Agent Management Fee (${"%.1f".format(Locale.US, feePct)}%):", fontSize = 12.sp, color = Color.Gray)
                                Text("-$%.2f".format(Locale.US, calculatedFee), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                            }
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Your Yield (Net Payout):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "$%.2f".format(Locale.US, if (pay.isDisbursed) pay.pushedToLandlordAmount else netRemaining),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (pay.isDisbursed) Color(0xFF0F5132) else MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Timestamp: " + SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(pay.timestamp)),
                                fontSize = 9.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------------------------------
// LANDLORD DEMANDS & EXECUTIVES NOTICES BOARD
// --------------------------------------------------------------------------------------------------
@Composable
fun LandlordNoticesScreen(viewModel: PropertyViewModel, notices: List<Notice>) {
    var rawTitle by remember { mutableStateOf("") }
    var rawText by remember { mutableStateOf("") }
    var isPaymentDemand by remember { mutableStateOf(false) }
    var demandValue by remember { mutableStateOf("1500") }
    var feedExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Administrative Agent Dispatcher", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Request payment payouts and send general operational notices directly to the property agent.", fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        // Dispatch Control Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Compose Dispatch to Marcus Vance (Agent)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isPaymentDemand,
                        onCheckedChange = { isPaymentDemand = it },
                        modifier = Modifier.testTag("landlord_is_demand_chk")
                    )
                    Text("This is an Urgent Cash Payout Demand", fontSize = 13.sp)
                }

                if (!isPaymentDemand) {
                    OutlinedTextField(
                        value = rawTitle,
                        onValueChange = { rawTitle = it },
                        label = { Text("Directive Header (e.g. Broken Fence Repair)") },
                        modifier = Modifier.fillMaxWidth().testTag("landlord_notice_title"),
                        singleLine = true
                    )
                } else {
                    OutlinedTextField(
                        value = demandValue,
                        onValueChange = { demandValue = it },
                        label = { Text("Disbursal Cash Sum Demanded ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("landlord_demand_amt"),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("Notice / Dispatch message context details") },
                    modifier = Modifier.fillMaxWidth().height(80.dp).testTag("landlord_notice_msg")
                )

                Button(
                    onClick = {
                        if (isPaymentDemand) {
                            val amt = demandValue.toDoubleOrNull() ?: 1500.0
                            viewModel.demandPaymentFromAgent(rawText, amt)
                        } else {
                            viewModel.sendNoticeToAgent(rawTitle, rawText)
                        }
                        rawTitle = ""
                        rawText = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_landlord_notice_btn")
                ) {
                    Icon(Icons.Filled.Send, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Dispatch Command Notice", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth().clickable { feedExpanded = !feedExpanded }.testTag("toggle_notices_feed_btn"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Historical Dispatches Feed", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Past payouts, communications, and emergency requests.", fontSize = 11.sp, color = Color.Gray)
                }
                Icon(
                    imageVector = if (feedExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Toggle dispatches feed",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (feedExpanded) {
            val filterNotices = notices.filter { it.type == "LANDLORD_NOTICE" || it.type == "PAY_RES_DEMAND" || it.type == "DEMAND_NOTICE" }

            if (filterNotices.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No communications registered in feed.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filterNotices) { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("notices_feed_item_${log.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (log.type == "PAY_RES_DEMAND") {
                                            "Payout Demand (₦${log.linkedAmount})"
                                        } else if (log.type == "DEMAND_NOTICE") {
                                            "📢 Tenant Rent Demand (₦${log.linkedAmount})"
                                        } else {
                                            log.title
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (log.type == "PAY_RES_DEMAND") {
                                            Color(0xFFC0392B)
                                        } else if (log.type == "DEMAND_NOTICE") {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (log.status) {
                                                    "PENDING" -> MaterialTheme.colorScheme.errorContainer
                                                    "ACCEPTED" -> Color(0xFFD1E7DD)
                                                    else -> Color(0xFFE2E8F0)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = log.status,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (log.status) {
                                                "PENDING" -> MaterialTheme.colorScheme.error
                                                "ACCEPTED" -> Color(0xFF0F5132)
                                                else -> Color.Gray
                                            }
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(log.message, fontSize = 13.sp, color = Color.DarkGray)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Dispatched: " + SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(log.timestamp)),
                                    fontSize = 10.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------------------------------
// SUPER ADMIN CENTRAL CONTROL DASHBOARD
// --------------------------------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboard(
    tab: String,
    viewModel: PropertyViewModel,
    allUsers: List<User>,
    properties: List<Property>,
    complaints: List<Complaint>,
    payments: List<Payment>
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf("ALL") }
    var activeEditUser by remember { mutableStateOf<User?>(null) }
    var activeDirectoryType by remember { mutableStateOf<String?>(null) } // "TENANT", "AGENT", "LANDLORD", "PROPERTY", "UNIT"
    
    // Admin Edit Dialog
    if (activeEditUser != null) {
        val user = activeEditUser!!
        var editName by remember { mutableStateOf(user.name) }
        var editEmail by remember { mutableStateOf(user.email) }
        var editPhone by remember { mutableStateOf(user.phoneNumber) }
        var editRole by remember { mutableStateOf(user.role) }
        var editApproved by remember { mutableStateOf(user.isApproved) }
        var editIsChatEnabled by remember { mutableStateOf(user.isChatEnabled) }
        var editUsername by remember { mutableStateOf(user.username) }
        var editPassword by remember { mutableStateOf(user.password) }
        var editSuccessMessage by remember { mutableStateOf(false) }
        var customStatusMessage by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { activeEditUser = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ManageAccounts, null, tint = MaterialTheme.colorScheme.primary)
                    Text("Super-User Profile Editor", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("Modify system credentials and parameters for this account directly.", fontSize = 12.sp, color = Color.Gray)
                    
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_edit_name"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_edit_email"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_edit_phone"),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editUsername,
                            onValueChange = { editUsername = it },
                            label = { Text("Username") },
                            modifier = Modifier.weight(1f).testTag("admin_edit_username"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editPassword,
                            onValueChange = { editPassword = it },
                            label = { Text("Password") },
                            modifier = Modifier.weight(1f).testTag("admin_edit_password"),
                            singleLine = true
                        )
                    }

                    Text("System Security Role", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("TENANT", "AGENT", "LANDLORD", "SUPER_ADMIN").forEach { r ->
                            ElevatedFilterChip(
                                selected = editRole == r,
                                onClick = { editRole = r },
                                label = { Text(r, fontSize = 10.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Approved / Active Status", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Switch(
                            checked = editApproved,
                            onCheckedChange = { editApproved = it }
                        )
                    }

                    if (editRole == "TENANT") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Chat Access Permission", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Switch(
                                checked = editIsChatEnabled,
                                onCheckedChange = { editIsChatEnabled = it }
                            )
                        }
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    Text("Administrative Utilities", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                customStatusMessage = "Dispatched Password Reset Link to ${editEmail}: https://propease.ng/reset/${editUsername}"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.Send, null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Send Reset Link", fontSize = 10.sp)
                        }

                        Button(
                            onClick = {
                                val randomDigits = (1000..9999).random()
                                editPassword = "Prop$randomDigits"
                                customStatusMessage = "Generated random password: 'Prop$randomDigits'!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.Key, null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Auto-generate Pass", fontSize = 10.sp)
                        }
                    }

                    if (customStatusMessage.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEFF6FF))
                                .padding(8.dp)
                        ) {
                            Text(customStatusMessage, fontSize = 11.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (editSuccessMessage) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD1E7DD))
                                .padding(8.dp)
                        ) {
                            Text("✅ Settings applied securely!", fontSize = 11.sp, color = Color(0xFF0F5132), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            viewModel.deleteUserDirectly(user.id)
                            activeEditUser = null
                        }
                    ) {
                        Icon(Icons.Filled.Delete, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove")
                    }
                    Button(
                        onClick = {
                            viewModel.updateUserFromAdmin(user.id, editName, editEmail, editRole, editPhone, editApproved, editUsername, editPassword, editIsChatEnabled)
                            editSuccessMessage = true
                        }
                    ) {
                        Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Apply")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { activeEditUser = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Comprehensive Active Directory Management Pane
    if (activeDirectoryType != null) {
        val dir = activeDirectoryType!!
        var showAddForm by remember { mutableStateOf(false) }
        var resetLinkMessage by remember { mutableStateOf("") }
        
        // Add User form state fields
        var newName by remember { mutableStateOf("") }
        var newEmail by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        var newUsername by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        
        // Add Property/Unit form state fields
        var propName by remember { mutableStateOf("") }
        var propAddress by remember { mutableStateOf("") }
        var propRent by remember { mutableStateOf("1200") }
        var propType by remember { mutableStateOf("Residential") }
        var propLandlordId by remember { mutableStateOf(0) }
        var propAgentId by remember { mutableStateOf(0) }
        var propTenantId by remember { mutableStateOf(0) }
        
        var lDropdown by remember { mutableStateOf(false) }
        var aDropdown by remember { mutableStateOf(false) }
        var tDropdown by remember { mutableStateOf(false) }
        var ptDropdown by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { activeDirectoryType = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = when (dir) {
                            "TENANT" -> Icons.Filled.Group
                            "AGENT" -> Icons.Filled.SupportAgent
                            "LANDLORD" -> Icons.Filled.RealEstateAgent
                            "PROPERTY" -> Icons.Filled.Business
                            else -> Icons.Filled.HomeWork
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Manage system ${dir}s", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Box(modifier = Modifier.width(500.dp).heightIn(max = 500.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Central authority directory for viewing, adding, removing, and resetting accounts.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        if (resetLinkMessage.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFEFF6FF))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text("🔑 DIRECT RESET DETAILS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF1D4ED8))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(resetLinkMessage, fontSize = 11.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = { resetLinkMessage = "" }, modifier = Modifier.align(Alignment.End)) {
                                        Text("Dismiss", fontSize = 10.sp, color = Color(0xFF1D4ED8))
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { showAddForm = !showAddForm },
                            colors = ButtonDefaults.buttonColors(containerColor = if (showAddForm) Color.Gray else Color(0xFF1E1E24)),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("btn_toggle_add_${dir.lowercase()}"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(if (showAddForm) Icons.Filled.Close else Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showAddForm) "Cancel Form" else "Add New ${dir}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        if (showAddForm) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF1F5F9))
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("New Registration Parameters", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.DarkGray)
                                
                                if (dir == "TENANT" || dir == "AGENT" || dir == "LANDLORD") {
                                    OutlinedTextField(
                                        value = newName,
                                        onValueChange = { newName = it },
                                        label = { Text("Full Name", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_user_name_field"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = newEmail,
                                        onValueChange = { newEmail = it },
                                        label = { Text("Email Address", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_user_email_field"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = newPhone,
                                        onValueChange = { newPhone = it },
                                        label = { Text("Phone Number", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_user_phone_field"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = newUsername,
                                        onValueChange = { newUsername = it },
                                        label = { Text("Login Username", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_user_username_field"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = newPassword,
                                        onValueChange = { newPassword = it },
                                        label = { Text("Initial Security Password", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_user_password_field"),
                                        singleLine = true
                                    )
                                    Button(
                                        onClick = {
                                            if (newName.isNotBlank() && newEmail.isNotBlank()) {
                                                viewModel.addUserDirectly(newName, newEmail, dir, newPhone, newUsername, newPassword)
                                                newName = ""; newEmail = ""; newPhone = ""; newUsername = ""; newPassword = ""
                                                showAddForm = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("submit_add_user"),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("Register and Activate Profile", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    // ADD PROPERTY OR UNIT
                                    OutlinedTextField(
                                        value = propName,
                                        onValueChange = { propName = it },
                                        label = { Text("Title (e.g. Unit 302 / Lekki)", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_prop_title"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = propAddress,
                                        onValueChange = { propAddress = it },
                                        label = { Text("Full Location Address", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_prop_address"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = propRent,
                                        onValueChange = { propRent = it },
                                        label = { Text("Base Global Rent (\$USD/mo)", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("add_prop_rent"),
                                        singleLine = true
                                    )
                                    
                                    Text("Unit Usage Classification", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Box {
                                        Button(onClick = { ptDropdown = true }) { Text(propType, fontSize = 11.sp) }
                                        DropdownMenu(expanded = ptDropdown, onDismissRequest = { ptDropdown = false }) {
                                            listOf("Residential", "Commercial", "Office Space", "Warehouse").forEach { type ->
                                                DropdownMenuItem(text = { Text(type, fontSize = 11.sp) }, onClick = { propType = type; ptDropdown = false })
                                            }
                                        }
                                    }
                                    
                                    val landlords = allUsers.filter { it.role == "LANDLORD" }
                                    val agents = allUsers.filter { it.role == "AGENT" }
                                    val tenants = allUsers.filter { it.role == "TENANT" }
                                    
                                    Text("Assign Landowner (Landlord)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Box {
                                        Button(onClick = { lDropdown = true }) {
                                            Text(landlords.firstOrNull { it.id == propLandlordId }?.name ?: "Select Landlord", fontSize = 11.sp)
                                        }
                                        DropdownMenu(expanded = lDropdown, onDismissRequest = { lDropdown = false }) {
                                            landlords.forEach { l ->
                                                DropdownMenuItem(text = { Text(l.name, fontSize = 11.sp) }, onClick = { propLandlordId = l.id; lDropdown = false })
                                            }
                                        }
                                    }
                                    
                                    Text("Assign Portfolio Agent Office", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Box {
                                        Button(onClick = { aDropdown = true }) {
                                            Text(agents.firstOrNull { it.id == propAgentId }?.name ?: "Select Agent", fontSize = 11.sp)
                                        }
                                        DropdownMenu(expanded = aDropdown, onDismissRequest = { aDropdown = false }) {
                                            agents.forEach { a ->
                                                DropdownMenuItem(text = { Text(a.name, fontSize = 11.sp) }, onClick = { propAgentId = a.id; aDropdown = false })
                                            }
                                        }
                                    }

                                    Text("Assign Current Tenant (Or vacant)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Box {
                                        Button(onClick = { tDropdown = true }) {
                                            Text(tenants.firstOrNull { it.id == propTenantId }?.name ?: "Vacant", fontSize = 11.sp)
                                        }
                                        DropdownMenu(expanded = tDropdown, onDismissRequest = { tDropdown = false }) {
                                            tenants.forEach { t ->
                                                DropdownMenuItem(text = { Text(t.name, fontSize = 11.sp) }, onClick = { propTenantId = t.id; tDropdown = false })
                                            }
                                            DropdownMenuItem(text = { Text("VACANT", fontSize = 11.sp) }, onClick = { propTenantId = 0; tDropdown = false })
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (propName.isNotBlank() && propAddress.isNotBlank()) {
                                                val rentVal = propRent.toDoubleOrNull() ?: 1200.0
                                                viewModel.createPropertyDirectly(propName, propAddress, propLandlordId, propAgentId, propTenantId, rentVal, propType)
                                                propName = ""; propAddress = ""; propRent = "1200"; propLandlordId = 0; propAgentId = 0; propTenantId = 0
                                                showAddForm = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("submit_add_prop"),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("Deploy Property Unit Asset", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            // Directory list view
                            LazyColumn(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (dir == "TENANT" || dir == "AGENT" || dir == "LANDLORD") {
                                    val filteredUsers = allUsers.filter { it.role == dir }
                                    if (filteredUsers.isEmpty()) {
                                        item {
                                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                                Text("No ${dir.lowercase()} profiles found in system.", color = Color.Gray, fontSize = 12.sp)
                                            }
                                        }
                                    } else {
                                        items(filteredUsers) { user ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth().testTag("dir_item_${user.id}"),
                                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                            Text(user.email, fontSize = 11.sp, color = Color.Gray)
                                                            if (user.phoneNumber.isNotEmpty()) {
                                                                Text("📞 ${user.phoneNumber}", fontSize = 10.sp, color = Color.Gray)
                                                            }
                                                            Text("Username: ${user.username} • Secret: ${user.password}", fontSize = 11.sp, color = Color.DarkGray, fontWeight = FontWeight.SemiBold)
                                                        }
                                                        
                                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            IconButton(
                                                                onClick = {
                                                                    resetLinkMessage = "Generated link for ${user.name}: https://propease.ng/reset/${user.username}?token=SA-${(100000..999999).random()}"
                                                                },
                                                                modifier = Modifier.size(32.dp).testTag("btn_reset_${user.id}")
                                                            ) {
                                                                Icon(Icons.Filled.Key, "Reset Link", tint = Color(0xFF1D4ED8), modifier = Modifier.size(16.dp))
                                                            }
                                                            
                                                            IconButton(
                                                                onClick = {
                                                                    viewModel.deleteUserDirectly(user.id)
                                                                },
                                                                modifier = Modifier.size(32.dp).testTag("btn_delete_${user.id}")
                                                            ) {
                                                                Icon(Icons.Filled.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // PROPERTIES / UNITS
                                    val filteredProps = properties
                                    if (filteredProps.isEmpty()) {
                                        item {
                                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                                Text("No properties found in system directory.", color = Color.Gray, fontSize = 12.sp)
                                            }
                                        }
                                    } else {
                                        items(filteredProps) { prop ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth().testTag("dir_prop_item_${prop.id}"),
                                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                            Text(prop.address, fontSize = 11.sp, color = Color.Gray)
                                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                                Text("Rent: \$${prop.rentAmount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                                                                val isOccupied = prop.tenantId > 0
                                                                Box(
                                                                    modifier = Modifier
                                                                        .clip(RoundedCornerShape(6.dp))
                                                                        .background(if (isOccupied) Color(0xFFE0F2FE) else Color(0xFFFEF3C7))
                                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text(if (isOccupied) "Occupied" else "Vacant", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isOccupied) Color(0xFF0369A1) else Color(0xFFB45309))
                                                                }
                                                            }
                                                            if (prop.tenantId > 0) {
                                                                val tenant = allUsers.firstOrNull { it.id == prop.tenantId }
                                                                Text("Tenant Occupant: ${tenant?.name ?: "ID #${prop.tenantId}"}", fontSize = 11.sp, color = Color.DarkGray)
                                                            }
                                                        }
                                                        
                                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            IconButton(
                                                                onClick = {
                                                                    if (prop.tenantId > 0) {
                                                                        val tenant = allUsers.firstOrNull { it.id == prop.tenantId }
                                                                        resetLinkMessage = "Generated link for occupying tenant (${tenant?.name ?: "ID ${prop.tenantId}"}): https://propease.ng/reset/${tenant?.username ?: "tenant"}"
                                                                    } else {
                                                                        resetLinkMessage = "Bypass Vacant Lock Code generated successfully: Prop-KEY-${(1000..9999).random()} for administrative override control."
                                                                    }
                                                                },
                                                                modifier = Modifier.size(32.dp).testTag("btn_reset_prop_${prop.id}")
                                                            ) {
                                                                Icon(Icons.Filled.Key, "Reset Pass/Lock Link", tint = Color(0xFF1D4ED8), modifier = Modifier.size(16.dp))
                                                            }
                                                            
                                                            IconButton(
                                                                onClick = {
                                                                    viewModel.deletePropertyDirectly(prop.id)
                                                                },
                                                                modifier = Modifier.size(32.dp).testTag("btn_delete_prop_${prop.id}")
                                                            ) {
                                                                Icon(Icons.Filled.Delete, "Delete Prop", tint = Color.Red, modifier = Modifier.size(16.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { activeDirectoryType = null }) {
                    Text("Close Directory")
                }
            }
        )
    }

    when (tab) {
        "home" -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Panel
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E24))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Super Admin Terminal", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                                    Text("System-wide directories under active control", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }

                // Core Stats Counters Grid Layout
                item {
                    val pendingCount = allUsers.count { !it.isApproved }
                    val tenantCount = allUsers.count { it.role == "TENANT" }
                    val agentCount = allUsers.count { it.role == "AGENT" }
                    val landlordCount = allUsers.count { it.role == "LANDLORD" }
                    val propertyCount = properties.size
                    val unitCount = properties.size // Properties are equivalent to lease units

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "CLICK DIRECTORIES TO VIEW, REMOVE, ADD, OR SEND PASSWORD RESET",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )

                        // Row 1: Tenants, Agents, Landlords
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Tenants Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeDirectoryType = "TENANT" }
                                    .testTag("admin_stat_tenants"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.Group, "Tenants", tint = Color(0xFF0284C7), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Tenants", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text("$tenantCount", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF0F172A))
                                    Text("Manage List ➔", fontSize = 9.sp, color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
                                }
                            }

                            // Agents Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeDirectoryType = "AGENT" }
                                    .testTag("admin_stat_agents"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.SupportAgent, "Agents", tint = Color(0xFFD97706), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Agents", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text("$agentCount", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF0F172A))
                                    Text("Manage List ➔", fontSize = 9.sp, color = Color(0xFFD97706), fontWeight = FontWeight.Bold)
                                }
                            }

                            // Landlords Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeDirectoryType = "LANDLORD" }
                                    .testTag("admin_stat_landlords"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.RealEstateAgent, "Landlords", tint = Color(0xFF059669), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Landlords", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text("$landlordCount", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF0F172A))
                                    Text("Manage List ➔", fontSize = 9.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Row 2: Properties, Units, Pending Approvals
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Properties Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeDirectoryType = "PROPERTY" }
                                    .testTag("admin_stat_properties"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.Business, "Properties", tint = Color(0xFF4F46E5), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Properties", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text("$propertyCount", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF0F172A))
                                    Text("Manage List ➔", fontSize = 9.sp, color = Color(0xFF4F46E5), fontWeight = FontWeight.Bold)
                                }
                            }

                            // Units Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeDirectoryType = "UNIT" }
                                    .testTag("admin_stat_units"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.HomeWork, "Units", tint = Color(0xFF0891B2), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Units", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text("$unitCount", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF0F172A))
                                    Text("Manage List ➔", fontSize = 9.sp, color = Color(0xFF0891B2), fontWeight = FontWeight.Bold)
                                }
                            }

                            // Pending Approvals Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_stat_pending"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (pendingCount > 0) Color(0xFFFEF2F2) else Color(0xFFF1F5F9)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (pendingCount > 0) Color(0xFFFCA5A5) else Color.LightGray.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Filled.Campaign,
                                        "Pending",
                                        tint = if (pendingCount > 0) Color(0xFFDC2626) else Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Pending Appr.", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text(
                                        "$pendingCount",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        color = if (pendingCount > 0) Color(0xFFDC2626) else Color(0xFF0F172A)
                                    )
                                    Text("See Dossiers", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Incoming Registrations Pending Approval Section
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Campaign, null, tint = Color(0xFFC0392B), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Incoming Registration Dossiers (Pending Approval)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                val unapprovedUsers = allUsers.filter { !it.isApproved }
                if (unapprovedUsers.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No incoming registrations in queue.", color = Color.Gray, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    items(unapprovedUsers) { pending ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBFD)),
                            border = BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(pending.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(pending.email, fontSize = 12.sp, color = Color.Gray)
                                        Text("📞 ${pending.phoneNumber}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (pending.role) {
                                                    "TENANT" -> Color(0xFFE0F2FE)
                                                    "AGENT" -> Color(0xFFFEF3C7)
                                                    else -> Color(0xFFECFDF5)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = pending.role,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = when (pending.role) {
                                                "TENANT" -> Color(0xFF0369A1)
                                                "AGENT" -> Color(0xFFB45309)
                                                else -> Color(0xFF047857)
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        onClick = { viewModel.approveUser(pending.id) }
                                    ) {
                                        Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Approve Account", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        modifier = Modifier.weight(0.5f),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                        border = BorderStroke(1.dp, Color.Red),
                                        onClick = { viewModel.deleteUserDirectly(pending.id) }
                                    ) {
                                        Text("Decline", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Spacer at bottom
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
        "users" -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("All User Accounts Directory", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Administrative dashboard to make instant live adjustments to roles, contact info, and activation terms.", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search users by name, role or email...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("ALL", "TENANT", "AGENT", "LANDLORD", "SUPER_ADMIN").forEach { filter ->
                        FilterChip(
                            selected = selectedRoleFilter == filter,
                            onClick = { selectedRoleFilter = filter },
                            label = { Text(filter, fontSize = 10.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                val filteredList = allUsers.filter {
                    val matchesSearch = it.name.contains(searchQuery, ignoreCase = true) || 
                                        it.email.contains(searchQuery, ignoreCase = true) ||
                                        it.role.contains(searchQuery, ignoreCase = true)
                    val matchesChip = selectedRoleFilter == "ALL" || it.role == selectedRoleFilter
                    matchesSearch && matchesChip
                }

                if (filteredList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No matching accounts found.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filteredList) { user ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeEditUser = user },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when (user.role) {
                                                        "SUPER_ADMIN" -> Color(0xFF1E1E24)
                                                        "AGENT" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                        "LANDLORD" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                                        else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (user.role) {
                                                    "SUPER_ADMIN" -> Icons.Filled.AdminPanelSettings
                                                    "AGENT" -> Icons.Filled.SupportAgent
                                                    "LANDLORD" -> Icons.Filled.RealEstateAgent
                                                    else -> Icons.Filled.Person
                                                },
                                                contentDescription = null,
                                                tint = when (user.role) {
                                                    "SUPER_ADMIN" -> Color.White
                                                    "AGENT" -> MaterialTheme.colorScheme.primary
                                                    "LANDLORD" -> MaterialTheme.colorScheme.secondary
                                                    else -> MaterialTheme.colorScheme.tertiary
                                                },
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("${user.role} • ${user.email}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (user.isApproved) Color(0xFFD1E7DD) else Color(0xFFFDE8E8))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = if (user.isApproved) "Active" else "Locked",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = if (user.isApproved) Color(0xFF0F5132) else Color(0xFFC0392B)
                                            )
                                        }
                                        Icon(Icons.Filled.Edit, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        "properties" -> {
            var showAddPropertyDialog by remember { mutableStateOf(false) }
            var propertySearchQuery by remember { mutableStateOf("") }
            var expandedPropertyId by remember { mutableStateOf<Int?>(null) }
            
            if (showAddPropertyDialog) {
                var propName by remember { mutableStateOf("") }
                var propAddress by remember { mutableStateOf("") }
                var propRent by remember { mutableStateOf("1500") }
                var propUnits by remember { mutableStateOf("1") }
                var propLandlordId by remember { mutableStateOf(0) }
                var propAgentId by remember { mutableStateOf(0) }
                var propTenantId by remember { mutableStateOf(0) }
                var propType by remember { mutableStateOf("Residential") }
                
                var lDropdown by remember { mutableStateOf(false) }
                var aDropdown by remember { mutableStateOf(false) }
                var tDropdown by remember { mutableStateOf(false) }
                var ptDropdown by remember { mutableStateOf(false) }

                // Checkboxes to create dynamic users on the fly
                var createNewLandlord by remember { mutableStateOf(false) }
                var newLName by remember { mutableStateOf("") }
                var newLEmail by remember { mutableStateOf("") }
                var newLPhone by remember { mutableStateOf("") }
                var newLUsername by remember { mutableStateOf("") }
                var newLPassword by remember { mutableStateOf("") }

                var createNewAgent by remember { mutableStateOf(false) }
                var newAName by remember { mutableStateOf("") }
                var newAEmail by remember { mutableStateOf("") }
                var newAPhone by remember { mutableStateOf("") }
                var newAUsername by remember { mutableStateOf("") }
                var newAPassword by remember { mutableStateOf("") }

                var createNewTenant by remember { mutableStateOf(false) }
                var newTName by remember { mutableStateOf("") }
                var newTEmail by remember { mutableStateOf("") }
                var newTPhone by remember { mutableStateOf("") }
                var newTUsername by remember { mutableStateOf("") }
                var newTPassword by remember { mutableStateOf("") }

                AlertDialog(
                    onDismissRequest = { showAddPropertyDialog = false },
                    title = { Text("Deploy Fresh Asset", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            OutlinedTextField(
                                value = propName,
                                onValueChange = { propName = it },
                                label = { Text("Property Title") },
                                modifier = Modifier.fillMaxWidth().testTag("add_prop_title_input")
                            )
                            OutlinedTextField(
                                value = propAddress,
                                onValueChange = { propAddress = it },
                                label = { Text("Full Location Address") },
                                modifier = Modifier.fillMaxWidth().testTag("add_prop_address_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = propUnits,
                                    onValueChange = { propUnits = it },
                                    label = { Text("Units") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f).testTag("add_prop_units_input")
                                )
                                OutlinedTextField(
                                    value = propRent,
                                    onValueChange = { propRent = it },
                                    label = { Text("Rent ($)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1.5f).testTag("add_prop_rent_input")
                                )
                            }
 
                            Text("Property Type Classification", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Box {
                                Button(onClick = { ptDropdown = true }, modifier = Modifier.testTag("add_prop_type_btn")) { Text(propType) }
                                DropdownMenu(expanded = ptDropdown, onDismissRequest = { ptDropdown = false }) {
                                    listOf("Residential", "Commercial", "Office Space", "Warehouse").forEach { type ->
                                        DropdownMenuItem(text = { Text(type) }, onClick = { propType = type; ptDropdown = false })
                                    }
                                }
                            }

                            val landlords = allUsers.filter { it.role == "LANDLORD" }
                            val agents = allUsers.filter { it.role == "AGENT" }
                            val tenants = allUsers.filter { it.role == "TENANT" }

                            // LANDLORD SECTION
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = createNewLandlord, onCheckedChange = { createNewLandlord = it }, modifier = Modifier.testTag("toggle_new_landlord_checkbox"))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Create New Landlord (Investor)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            if (createNewLandlord) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(value = newLName, onValueChange = { newLName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth().testTag("new_landlord_name"))
                                    OutlinedTextField(value = newLEmail, onValueChange = { newLEmail = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth().testTag("new_landlord_email"))
                                    OutlinedTextField(value = newLPhone, onValueChange = { newLPhone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth().testTag("new_landlord_phone"))
                                    OutlinedTextField(value = newLUsername, onValueChange = { newLUsername = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth().testTag("new_landlord_username"))
                                    OutlinedTextField(value = newLPassword, onValueChange = { newLPassword = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth().testTag("new_landlord_password"))
                                }
                            } else {
                                Text("Assign Investor (Landlord)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Box {
                                    val currentL = landlords.firstOrNull { it.id == propLandlordId }
                                    Button(onClick = { lDropdown = true }, modifier = Modifier.testTag("add_prop_landlord_dropdown_btn")) { Text(currentL?.name ?: "Tap to choose investor") }
                                    DropdownMenu(expanded = lDropdown, onDismissRequest = { lDropdown = false }) {
                                        landlords.forEach { l ->
                                            DropdownMenuItem(text = { Text(l.name) }, onClick = { propLandlordId = l.id; lDropdown = false })
                                        }
                                    }
                                }
                            }

                            // AGENT SECTION
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = createNewAgent, onCheckedChange = { createNewAgent = it }, modifier = Modifier.testTag("toggle_new_agent_checkbox"))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add New Portfolio Agent", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            if (createNewAgent) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(value = newAName, onValueChange = { newAName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth().testTag("new_agent_name"))
                                    OutlinedTextField(value = newAEmail, onValueChange = { newAEmail = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth().testTag("new_agent_email"))
                                    OutlinedTextField(value = newAPhone, onValueChange = { newAPhone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth().testTag("new_agent_phone"))
                                    OutlinedTextField(value = newAUsername, onValueChange = { newAUsername = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth().testTag("new_agent_username"))
                                    OutlinedTextField(value = newAPassword, onValueChange = { newAPassword = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth().testTag("new_agent_password"))
                                }
                            } else {
                                Text("Assign Portfolio Agent Office", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Box {
                                    val currentA = agents.firstOrNull { it.id == propAgentId }
                                    Button(onClick = { aDropdown = true }, modifier = Modifier.testTag("add_prop_agent_dropdown_btn")) { Text(currentA?.name ?: "Tap to choose officer") }
                                    DropdownMenu(expanded = aDropdown, onDismissRequest = { aDropdown = false }) {
                                        agents.forEach { a ->
                                            DropdownMenuItem(text = { Text(a.name) }, onClick = { propAgentId = a.id; aDropdown = false })
                                        }
                                    }
                                }
                            }

                            // TENANT SECTION
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = createNewTenant, onCheckedChange = { createNewTenant = it }, modifier = Modifier.testTag("toggle_new_tenant_checkbox"))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Assign New Tenant Profile", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            if (createNewTenant) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(value = newTName, onValueChange = { newTName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth().testTag("new_tenant_name"))
                                    OutlinedTextField(value = newTEmail, onValueChange = { newTEmail = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth().testTag("new_tenant_email"))
                                    OutlinedTextField(value = newTPhone, onValueChange = { newTPhone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth().testTag("new_tenant_phone"))
                                    OutlinedTextField(value = newTUsername, onValueChange = { newTUsername = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth().testTag("new_tenant_username"))
                                    OutlinedTextField(value = newTPassword, onValueChange = { newTPassword = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth().testTag("new_tenant_password"))
                                }
                            } else {
                                Text("Assign Tenant Occupant", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Box {
                                    val currentT = tenants.firstOrNull { it.id == propTenantId }
                                    Button(onClick = { tDropdown = true }, modifier = Modifier.testTag("add_prop_tenant_dropdown_btn")) { Text(currentT?.name ?: "Tap to select (Or vacant)") }
                                    DropdownMenu(expanded = tDropdown, onDismissRequest = { tDropdown = false }) {
                                        tenants.forEach { t ->
                                            DropdownMenuItem(text = { Text(t.name) }, onClick = { propTenantId = t.id; tDropdown = false })
                                        }
                                        DropdownMenuItem(text = { Text("Keep vacancy") }, onClick = { propTenantId = 0; tDropdown = false })
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            modifier = Modifier.testTag("deploy_asset_confirm_btn"),
                            onClick = {
                                val rentVal = propRent.toDoubleOrNull() ?: 1500.0
                                val unitsVal = propUnits.toIntOrNull() ?: 1
                                viewModel.createPropertyWithDynamicUsers(
                                    name = propName,
                                    address = propAddress,
                                    rentAmount = rentVal,
                                    propertyType = propType,
                                    unitsCount = unitsVal,
                                    
                                    assignNewLandlord = createNewLandlord,
                                    newLName = newLName,
                                    newLEmail = newLEmail,
                                    newLPhone = newLPhone,
                                    newLUsername = newLUsername,
                                    newLPassword = newLPassword,
                                    selectedLandlordId = propLandlordId,

                                    assignNewAgent = createNewAgent,
                                    newAName = newAName,
                                    newAEmail = newAEmail,
                                    newAPhone = newAPhone,
                                    newAUsername = newAUsername,
                                    newAPassword = newAPassword,
                                    selectedAgentId = propAgentId,

                                    assignNewTenant = createNewTenant,
                                    newTName = newTName,
                                    newTEmail = newTEmail,
                                    newTPhone = newTPhone,
                                    newTUsername = newTUsername,
                                    newTPassword = newTPassword,
                                    selectedTenantId = propTenantId
                                )
                                showAddPropertyDialog = false
                            }
                        ) {
                            Text("Deploy")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddPropertyDialog = false }) { Text("Cancel") }
                    }
                )
            }

            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Real Estate General Ledger", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Deploy or update core asset parameters.", fontSize = 12.sp, color = Color.Gray)
                    }
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24)),
                        onClick = { showAddPropertyDialog = true },
                        modifier = Modifier.testTag("new_asset_btn")
                    ) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Asset")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = propertySearchQuery,
                    onValueChange = { propertySearchQuery = it },
                    placeholder = { Text("Search properties by title/address...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.primary) },
                    modifier = Modifier.fillMaxWidth().testTag("property_ledger_search_field"),
                    singleLine = true,
                    trailingIcon = {
                        if (propertySearchQuery.isNotEmpty()) {
                            IconButton(onClick = { propertySearchQuery = "" }) {
                                Icon(Icons.Filled.Clear, null)
                            }
                        }
                    }
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                val filteredProperties = properties.filter {
                    it.name.contains(propertySearchQuery, ignoreCase = true) ||
                    it.address.contains(propertySearchQuery, ignoreCase = true) ||
                    it.propertyType.contains(propertySearchQuery, ignoreCase = true)
                }

                if (filteredProperties.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No properties match your search filter.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredProperties) { prop ->
                            val isExpanded = expandedPropertyId == prop.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedPropertyId = if (isExpanded) null else prop.id
                                    }
                                    .testTag("ledger_property_card_${prop.id}"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isExpanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Text(prop.address, fontSize = 12.sp, color = Color.Gray)
                                        }
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = "Expand/Collapse Item",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    if (!isExpanded) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val tenantName = allUsers.firstOrNull { it.id == prop.tenantId }?.name ?: "VACANT"
                                            Column {
                                                Text("Occupant", fontSize = 11.sp, color = Color.Gray)
                                                Text(tenantName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                            Column {
                                                Text("Total Units", fontSize = 11.sp, color = Color.Gray)
                                                Text("${prop.unitsCount} Units", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Rent Demand", fontSize = 11.sp, color = Color.Gray)
                                                Text("\$${prop.rentAmount}/mo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                        }
                                    } else {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                                        
                                        var editName by remember(prop) { mutableStateOf(prop.name) }
                                        var editAddress by remember(prop) { mutableStateOf(prop.address) }
                                        var editRent by remember(prop) { mutableStateOf(prop.rentAmount.toString()) }
                                        var editUnits by remember(prop) { mutableStateOf(prop.unitsCount.toString()) }
                                        var editType by remember(prop) { mutableStateOf(prop.propertyType) }
                                        var editLandlordId by remember(prop) { mutableStateOf(prop.landlordId) }
                                        var editAgentId by remember(prop) { mutableStateOf(prop.agentId) }
                                        var editTenantId by remember(prop) { mutableStateOf(prop.tenantId) }

                                        var lEditDropdown by remember { mutableStateOf(false) }
                                        var aEditDropdown by remember { mutableStateOf(false) }
                                        var tEditDropdown by remember { mutableStateOf(false) }
                                        var ptEditDropdown by remember { mutableStateOf(false) }

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Adjust Asset Parameters", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                            
                                            OutlinedTextField(
                                                value = editName,
                                                onValueChange = { editName = it },
                                                label = { Text("Property Title") },
                                                modifier = Modifier.fillMaxWidth().testTag("edit_prop_name_${prop.id}")
                                            )
                                            
                                            OutlinedTextField(
                                                value = editAddress,
                                                onValueChange = { editAddress = it },
                                                label = { Text("Full Location Address") },
                                                modifier = Modifier.fillMaxWidth().testTag("edit_prop_address_${prop.id}")
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = editUnits,
                                                    onValueChange = { editUnits = it },
                                                    label = { Text("Units") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier.weight(1f).testTag("edit_prop_units_${prop.id}")
                                                )
                                                OutlinedTextField(
                                                    value = editRent,
                                                    onValueChange = { editRent = it },
                                                    label = { Text("Rent ($)") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                    modifier = Modifier.weight(1.5f).testTag("edit_prop_rent_${prop.id}")
                                                )
                                            }

                                            Text("Classification", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                                            Box {
                                                Button(onClick = { ptEditDropdown = true }, modifier = Modifier.testTag("edit_prop_type_btn_${prop.id}")) {
                                                    Text(editType)
                                                }
                                                DropdownMenu(expanded = ptEditDropdown, onDismissRequest = { ptEditDropdown = false }) {
                                                    listOf("Residential", "Commercial", "Office Space", "Warehouse").forEach { type ->
                                                        DropdownMenuItem(text = { Text(type) }, onClick = { editType = type; ptEditDropdown = false })
                                                    }
                                                }
                                            }

                                            val landlords = allUsers.filter { it.role == "LANDLORD" }
                                            val agents = allUsers.filter { it.role == "AGENT" }
                                            val tenants = allUsers.filter { it.role == "TENANT" }

                                            Text("Landlord", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                                            Box {
                                                val currentL = landlords.firstOrNull { it.id == editLandlordId }
                                                Button(onClick = { lEditDropdown = true }, modifier = Modifier.testTag("edit_prop_landlord_btn_${prop.id}")) {
                                                    Text(currentL?.name ?: "Tap to choose landlord")
                                                }
                                                DropdownMenu(expanded = lEditDropdown, onDismissRequest = { lEditDropdown = false }) {
                                                    landlords.forEach { l ->
                                                        DropdownMenuItem(text = { Text(l.name) }, onClick = { editLandlordId = l.id; lEditDropdown = false })
                                                    }
                                                }
                                            }

                                            Text("Agent", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                                            Box {
                                                val currentA = agents.firstOrNull { it.id == editAgentId }
                                                Button(onClick = { aEditDropdown = true }, modifier = Modifier.testTag("edit_prop_agent_btn_${prop.id}")) {
                                                    Text(currentA?.name ?: "Tap to choose agent")
                                                }
                                                DropdownMenu(expanded = aEditDropdown, onDismissRequest = { aEditDropdown = false }) {
                                                    agents.forEach { a ->
                                                        DropdownMenuItem(text = { Text(a.name) }, onClick = { editAgentId = a.id; aEditDropdown = false })
                                                    }
                                                }
                                            }

                                            Text("Tenant Occupant", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                                            Box {
                                                val currentT = tenants.firstOrNull { it.id == editTenantId }
                                                Button(onClick = { tEditDropdown = true }, modifier = Modifier.testTag("edit_prop_tenant_btn_${prop.id}")) {
                                                    Text(currentT?.name ?: "Vacant / Unoccupied")
                                                }
                                                DropdownMenu(expanded = tEditDropdown, onDismissRequest = { tEditDropdown = false }) {
                                                    tenants.forEach { t ->
                                                        DropdownMenuItem(text = { Text(t.name) }, onClick = { editTenantId = t.id; tEditDropdown = false })
                                                    }
                                                    DropdownMenuItem(text = { Text("VACANT") }, onClick = { editTenantId = 0; tEditDropdown = false })
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))
                                            
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    modifier = Modifier.weight(1f).testTag("save_prop_btn_${prop.id}"),
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                                    onClick = {
                                                        val rentVal = editRent.toDoubleOrNull() ?: prop.rentAmount
                                                        val unitsVal = editUnits.toIntOrNull() ?: prop.unitsCount
                                                        viewModel.updatePropertyDirectly(
                                                            propertyId = prop.id,
                                                            name = editName,
                                                            address = editAddress,
                                                            landlordId = editLandlordId,
                                                            agentId = editAgentId,
                                                            tenantId = editTenantId,
                                                            rentAmount = rentVal,
                                                            propertyType = editType,
                                                            unitsCount = unitsVal
                                                        )
                                                        expandedPropertyId = null
                                                    }
                                                ) {
                                                    Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Save", fontSize = 12.sp)
                                                }

                                                Button(
                                                    modifier = Modifier.weight(1f).testTag("delete_prop_btn_${prop.id}"),
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                    onClick = {
                                                        viewModel.deletePropertyDirectly(prop.id)
                                                        expandedPropertyId = null
                                                    }
                                                ) {
                                                    Icon(Icons.Filled.Delete, null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Delete", fontSize = 12.sp)
                                                }

                                                OutlinedButton(
                                                    modifier = Modifier.weight(1f).testTag("cancel_prop_btn_${prop.id}"),
                                                    onClick = {
                                                        expandedPropertyId = null
                                                    }
                                                ) {
                                                    Text("Cancel", fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
