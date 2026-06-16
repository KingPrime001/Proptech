package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Chat
import com.example.data.Complaint
import com.example.data.GuestAccess
import com.example.data.Notice
import com.example.data.Payment
import com.example.data.Property
import com.example.data.PropertyRepository
import com.example.data.User
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class PropertyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PropertyRepository
    
    // UI state for logged-in user
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Screen navigation state inside our dashboard (Home, Complaints, Payments, GuestAccess, DirectChat, Reports, Notices)
    private val _currentTab = MutableStateFlow("home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    private val sharedPrefs = application.getSharedPreferences("propease_prefs", Context.MODE_PRIVATE)

    // Global theme state: "LIGHT", "DARK", or "SYSTEM"
    private val _themeMode = MutableStateFlow(sharedPrefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        sharedPrefs.edit().putString("theme_mode", mode).apply()
    }

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PropertyRepository(database.propertyDao())
        
        // Seed initial landlord, agent, tenant if empty
        viewModelScope.launch {
            repository.seedMockDataIfEmpty()
            // Leave _currentUser as null on startup so they start at our adjusted login page
            _currentUser.value = null
        }
    }

    // Dynamic lists that reactively observe database based on user login
    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProperties: StateFlow<List<Property>> = repository.allProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allComplaints: StateFlow<List<Complaint>> = repository.allComplaints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChats: StateFlow<List<Chat>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotices: StateFlow<List<Notice>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Role-filtered streams
    val propertiesForUser: StateFlow<List<Property>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else when (user.role) {
                "TENANT" -> repository.getPropertiesByTenant(user.id)
                "LANDLORD" -> repository.getPropertiesByLandlord(user.id)
                else -> repository.allProperties
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val complaintsForUser: StateFlow<List<Complaint>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else when (user.role) {
                "TENANT" -> repository.getComplaintsByTenant(user.id)
                else -> repository.allComplaints // Agent and Landlord can see all complaints
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentsForUser: StateFlow<List<Payment>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else when (user.role) {
                "TENANT" -> repository.getPaymentsByTenant(user.id)
                else -> repository.allPayments // Agent and Landlord see total payment list
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val guestsForUser: StateFlow<List<GuestAccess>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else when (user.role) {
                "TENANT" -> repository.getGuestsByTenant(user.id)
                else -> flow {
                    // Non-tenants see guest codes for ease of inspection
                    repository.getGuestsByTenant(3).collect { emit(it) }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val noticesForUser: StateFlow<List<Notice>> = currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else if (user.role == "LANDLORD") {
                combine(repository.allNotices, repository.allProperties) { noticesList, propsList ->
                    val myTenantIds = propsList.filter { it.landlordId == user.id && it.tenantId > 0 }.map { it.tenantId }.toSet()
                    noticesList.filter { notice ->
                        notice.receiverId == user.id ||
                        notice.receiverId == -1 ||
                        notice.senderId == user.id ||
                        (notice.type == "DEMAND_NOTICE" && myTenantIds.contains(notice.receiverId))
                    }
                }
            } else {
                repository.getNoticesForUser(user.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedTenantIdForAgent = kotlinx.coroutines.flow.MutableStateFlow<Int?>(null)

    fun selectTenantForAgentChat(tenantId: Int) {
        selectedTenantIdForAgent.value = tenantId
    }

    // Chat is between tenant and agent
    val chatHistory: StateFlow<List<Chat>> = combine(allChats, currentUser, selectedTenantIdForAgent) { chats, user, sTenantId ->
        if (user == null) emptyList()
        else {
            val agent = allUsers.value.firstOrNull { it.role == "AGENT" }
            if (user.role == "TENANT") {
                val targetAgentId = agent?.id ?: 1
                chats.filter { 
                    (it.senderId == targetAgentId && it.receiverId == user.id) || 
                    (it.senderId == user.id && it.receiverId == targetAgentId) 
                }
            } else {
                val activeTenantId = sTenantId ?: allUsers.value.firstOrNull { it.role == "TENANT" }?.id
                if (agent != null && activeTenantId != null) {
                    chats.filter { 
                        (it.senderId == agent.id && it.receiverId == activeTenantId) || 
                        (it.senderId == activeTenantId && it.receiverId == agent.id) 
                    }
                } else {
                    emptyList()
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun login(user: User) {
        _currentUser.value = user
        _currentTab.value = "home"
    }

    fun switchUserWithoutTabReset(user: User) {
        _currentUser.value = user
    }

    fun logout() {
        _currentUser.value = null
    }

    fun setTab(tab: String) {
        _currentTab.value = tab
    }

    // Register a new user simulation
    fun registerNewUser(name: String, email: String, role: String, phone: String, username: String = "", password: String = "") {
        viewModelScope.launch {
            val finalUsername = if (username.isBlank()) name.lowercase().replace(" ", "") else username
            val finalPassword = if (password.isBlank()) "password" else password
            val newUser = User(
                name = name,
                role = role,
                email = email,
                phoneNumber = phone,
                isApproved = false,
                username = finalUsername,
                password = finalPassword
            )
            val id = repository.insertUser(newUser).toInt()
            
            // If they are a tenant, automatically assign them properties to play around with
            if (role == "TENANT") {
                val agent = allUsers.value.firstOrNull { it.role == "AGENT" }
                val landlord = allUsers.value.firstOrNull { it.role == "LANDLORD" }
                if (agent != null && landlord != null) {
                    repository.insertProperty(
                        Property(
                            name = "New Renting Unit #" + (100 + id),
                            address = "901 Premium Boulevard",
                            landlordId = landlord.id,
                            agentId = agent.id,
                            tenantId = id,
                            rentAmount = 1800.0,
                            outstandingRent = 1800.0
                        )
                    )
                }
            }
            // Do NOT log in unapproved user automatically
            _registrationSuccessMessage.value = "Registration Successful! Your credentials have been locked and submitted for administrative approval. Verification details have been transmitted to tosindf@gmail.com. Please contact the Super Admin."
        }
    }

    // Tenant makes complaints
    fun submitComplaint(propertyId: Int, title: String, description: String, category: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.insertComplaint(
                Complaint(
                    propertyId = propertyId,
                    tenantId = user.id,
                    title = title,
                    description = description,
                    category = category,
                    status = "PENDING"
                )
            )
        }
    }

    // Manager updates complaint status (PENDING, IN_PROGRESS, RESOLVED)
    fun updateComplaintStatus(complaintId: Int, status: String) {
        viewModelScope.launch {
            repository.updateComplaintStatus(complaintId, status)
        }
    }

    // Tenant makes rent payment. Updates property outstanding rent if the payment goes through!
    fun submitPayment(propertyId: Int, amount: Double, paymentMethod: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val reference = "TXN-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
            val payment = Payment(
                propertyId = propertyId,
                tenantId = user.id,
                amount = amount,
                reference = reference,
                paymentMethod = paymentMethod,
                status = "SUCCESS"
            )
            repository.insertPayment(payment)
            
            // Deduct outstanding rent
            val props = propertiesForUser.value
            val targetProp = props.firstOrNull { it.id == propertyId }
            if (targetProp != null) {
                val newOutstanding = (targetProp.outstandingRent - amount).coerceAtLeast(0.0)
                repository.updateOutstandingRent(propertyId, newOutstanding)
            }
        }
    }

    // Landlord demands payment from Agent (adds to Notices table)
    fun demandPaymentFromAgent(message: String, amount: Double) {
        val landlord = currentUser.value ?: return
        val agent = allUsers.value.firstOrNull { it.role == "AGENT" } ?: return
        viewModelScope.launch {
            repository.insertNotice(
                Notice(
                    senderId = landlord.id,
                    receiverId = agent.id,
                    title = "Landlord Payment Demand",
                    message = message,
                    type = "PAY_RES_DEMAND",
                    linkedAmount = amount,
                    status = "PENDING"
                )
            )
        }
    }

    // Landlord sends notices to the agent
    fun sendNoticeToAgent(title: String, message: String) {
        val landlord = currentUser.value ?: return
        val agent = allUsers.value.firstOrNull { it.role == "AGENT" } ?: return
        viewModelScope.launch {
            repository.insertNotice(
                Notice(
                    senderId = landlord.id,
                    receiverId = agent.id,
                    title = title,
                    message = message,
                    type = "LANDLORD_NOTICE",
                    status = "PENDING"
                )
            )
        }
    }

    // Agent sends demand notices for rent (Prompt displayed on Tenant's Screen)
    fun sendRentDemand(tenantId: Int, propertyId: Int, amount: Double, message: String) {
        val agent = currentUser.value ?: return
        viewModelScope.launch {
            repository.insertNotice(
                Notice(
                    senderId = agent.id,
                    receiverId = tenantId,
                    title = "Rent Payment Urgently Required",
                    message = message,
                    type = "DEMAND_NOTICE",
                    linkedAmount = amount,
                    status = "PENDING"
                )
            )
        }
    }

    // Agent sends lease renewal notice (Displayed on Tenant's Home screen as warning)
    fun sendLeaseRenewalNotice(tenantId: Int, title: String, message: String) {
        val agent = currentUser.value ?: return
        viewModelScope.launch {
            repository.insertNotice(
                Notice(
                    senderId = agent.id,
                    receiverId = tenantId,
                    title = title,
                    message = message,
                    type = "DEMAND_NOTICE",
                    status = "PENDING"
                )
            )
        }
    }

    // Resolve / Dismiss active notices
    fun handleNoticeAction(noticeId: Int, accept: Boolean) {
        viewModelScope.launch {
            val status = if (accept) "ACCEPTED" else "DISMISSED"
            repository.updateNoticeStatus(noticeId, status)
        }
    }

    // Agent disburses collected rent to the landlord
    fun disburseRentToLandlord(paymentId: Int, pushedAmount: Double) {
        viewModelScope.launch {
            repository.disbursePayment(paymentId, pushedAmount)
        }
    }

    // Tenant generates access code for visitors
    fun generateGuestAccess(guestName: String, purpose: String, validHours: Int, propertyId: Int) {
        val user = currentUser.value ?: return
        val code = (100000 + (Math.random() * 900000).toInt()).toString()
        viewModelScope.launch {
            repository.insertGuestAccess(
                GuestAccess(
                    propertyId = propertyId,
                    tenantId = user.id,
                    guestName = guestName,
                    purpose = purpose,
                    passcode = code,
                    validFrom = System.currentTimeMillis(),
                    validUntil = System.currentTimeMillis() + (validHours * 60 * 60 * 1000L),
                    status = "ACTIVE"
                )
            )
        }
    }

    // Tenant revokes helper / guest access
    fun revokeGuestAccess(guestId: Int) {
        viewModelScope.launch {
            repository.updateGuestStatus(guestId, "REVOKED")
        }
    }

    // Direct chats between Tenant and Agent
    fun sendChatMessage(messageText: String) {
        val sender = currentUser.value ?: return
        viewModelScope.launch {
            val agent = allUsers.value.firstOrNull { it.role == "AGENT" }
            val tenant = allUsers.value.firstOrNull { it.role == "TENANT" }
            
            val receiverId = if (sender.role == "TENANT") {
                agent?.id ?: 1
            } else {
                selectedTenantIdForAgent.value ?: tenant?.id ?: 3
            }

            repository.insertChat(
                Chat(
                    senderId = sender.id,
                    receiverId = receiverId,
                    message = messageText,
                    senderRole = sender.role
                )
            )
        }
    }

    fun sendDirectChatMessage(receiverId: Int, messageText: String) {
        val sender = currentUser.value ?: return
        viewModelScope.launch {
            repository.insertChat(
                Chat(
                    senderId = sender.id,
                    receiverId = receiverId,
                    message = messageText,
                    senderRole = sender.role
                )
            )
        }
    }

    // Agent toggles chat permission for tenant
    fun setTenantChatPermission(tenantId: Int, enabled: Boolean) {
        viewModelScope.launch {
            repository.setUserChatPermission(tenantId, enabled)
            
            // If we are editing the details of the active tenant, make sure we reflect locally
            val user = currentUser.value
            if (user != null && user.id == tenantId) {
                _currentUser.value = user.copy(isChatEnabled = enabled)
            }
        }
    }

    // Agent can delete a tenant
    fun deleteTenant(tenantId: Int) {
        viewModelScope.launch {
            repository.deleteUser(tenantId)
        }
    }

    // Agent can add a new tenant and optionally assign them to a property
    fun addTenantByAgent(name: String, email: String, phone: String, propertyId: Int?) {
        viewModelScope.launch {
            val defaultUsername = name.lowercase().replace(" ", "")
            val newUser = User(
                name = name,
                role = "TENANT",
                email = email,
                phoneNumber = phone,
                username = defaultUsername,
                password = "password"
            )
            val insertedId = repository.insertUser(newUser).toInt()
            
            if (propertyId != null && propertyId > 0) {
                repository.assignTenantToProperty(propertyId, insertedId)
            }
        }
    }

    // Update detailed tenant profile info
    fun updateTenantDetails(tenantId: Int, name: String, email: String, phone: String, gender: String, workAddress: String, tenancyPeriod: String, amountPaidPeriod: Double) {
        viewModelScope.launch {
            val existing = repository.getUserById(tenantId)
            if (existing != null) {
                val updated = existing.copy(
                    name = name,
                    email = email,
                    phoneNumber = phone,
                    gender = gender,
                    workAddress = workAddress,
                    tenancyPeriod = tenancyPeriod,
                    amountPaidPeriod = amountPaidPeriod
                )
                repository.insertUser(updated)
            }
        }
    }

    // Update lease end timestamp to simulate countdown ranges
    fun updateTenantLeaseTimestamp(tenantId: Int, newTimestamp: Long) {
        viewModelScope.launch {
            val existing = repository.getUserById(tenantId)
            if (existing != null) {
                val updated = existing.copy(leaseEndTimestamp = newTimestamp)
                repository.insertUser(updated)
            }
        }
    }

    // Interactive helper: Update property rent & outstanding balance
    fun updatePropertyRentAndOutstanding(propertyId: Int, newRent: Double, newOutstanding: Double) {
        viewModelScope.launch {
            val list = propertiesForUser.value
            val target = list.firstOrNull { it.id == propertyId }
            if (target != null) {
                val updated = target.copy(rentAmount = newRent, outstandingRent = newOutstanding)
                repository.insertProperty(updated)
            }
        }
    }

    // Interactive helper: Update property classification type
    fun updatePropertyType(propertyId: Int, propertyType: String) {
        viewModelScope.launch {
            val list = propertiesForUser.value
            val target = list.firstOrNull { it.id == propertyId }
            if (target != null) {
                val updated = target.copy(propertyType = propertyType)
                repository.insertProperty(updated)
            }
        }
    }

    // Interactive helper: Change or assign tenant of a property
    fun assignTenantToPropertyDirect(propertyId: Int, tenantId: Int) {
        viewModelScope.launch {
            repository.assignTenantToProperty(propertyId, tenantId)
        }
    }

    // Interactive helper: Update property management fee percentage
    fun updatePropertyManagementFee(propertyId: Int, percentage: Double) {
        viewModelScope.launch {
            val list = allProperties.value
            val target = list.firstOrNull { it.id == propertyId }
            if (target != null) {
                val updated = target.copy(managementFeePercentage = percentage)
                repository.insertProperty(updated)
            }
        }
    }

    // Interactive helper: Disburse all pending rent payments to landlord on click
    fun disburseAllPaymentsToLandlordDirect(payments: List<Payment>) {
        viewModelScope.launch {
            payments.forEach { pay ->
                if (!pay.isDisbursed) {
                    val prop = allProperties.value.firstOrNull { it.id == pay.propertyId }
                    val feePercentage = prop?.managementFeePercentage ?: 0.0
                    val calculatedFee = pay.amount * (feePercentage / 100.0)
                    val pushedAmount = pay.amount - calculatedFee
                    repository.disbursePayment(pay.id, pushedAmount)
                }
            }
        }
    }

    private val _registrationSuccessMessage = MutableStateFlow<String?>(null)
    val registrationSuccessMessage: StateFlow<String?> = _registrationSuccessMessage.asStateFlow()

    fun clearRegistrationMessage() {
        _registrationSuccessMessage.value = null
    }

    // Super Admin: Approve a registered user
    fun approveUser(userId: Int) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null) {
                repository.insertUser(user.copy(isApproved = true))
            }
        }
    }

    // Super Admin: Delete a user
    fun deleteUserDirectly(userId: Int) {
        viewModelScope.launch {
            repository.deleteUser(userId)
        }
    }

    // Super Admin: Update registration profiles and roles live
    fun updateUserFromAdmin(userId: Int, name: String, email: String, role: String, phone: String, isApproved: Boolean, username: String, password: String, isChatEnabled: Boolean = true) {
        viewModelScope.launch {
            val existing = repository.getUserById(userId)
            if (existing != null) {
                val updated = existing.copy(
                    name = name,
                    email = email,
                    role = role,
                    phoneNumber = phone,
                    isApproved = isApproved,
                    username = username,
                    password = password,
                    isChatEnabled = isChatEnabled
                )
                repository.insertUser(updated)
            }
        }
    }

    // Super Admin: Deploy a new property asset
    fun createPropertyDirectly(name: String, address: String, landlordId: Int, agentId: Int, tenantId: Int, rentAmount: Double, propertyType: String = "Residential", unitsCount: Int = 1) {
        viewModelScope.launch {
            repository.insertProperty(
                Property(
                    name = name,
                    address = address,
                    landlordId = landlordId,
                    agentId = agentId,
                    tenantId = tenantId,
                    rentAmount = rentAmount,
                    outstandingRent = rentAmount,
                    propertyType = propertyType,
                    unitsCount = unitsCount
                )
            )
        }
    }

    // Super Admin: Update a property asset (including in-place adjustments)
    fun updatePropertyDirectly(propertyId: Int, name: String, address: String, landlordId: Int, agentId: Int, tenantId: Int, rentAmount: Double, propertyType: String, unitsCount: Int) {
        viewModelScope.launch {
            repository.insertProperty(
                Property(
                    id = propertyId,
                    name = name,
                    address = address,
                    landlordId = landlordId,
                    agentId = agentId,
                    tenantId = tenantId,
                    rentAmount = rentAmount,
                    outstandingRent = rentAmount,
                    propertyType = propertyType,
                    unitsCount = unitsCount
                )
            )
        }
    }

    // Super Admin: Create property with dynamically added landlord, agent, and tenant
    fun createPropertyWithDynamicUsers(
        name: String,
        address: String,
        rentAmount: Double,
        propertyType: String,
        unitsCount: Int,
        
        // Landlord
        assignNewLandlord: Boolean,
        newLName: String,
        newLEmail: String,
        newLPhone: String,
        newLUsername: String,
        newLPassword: String,
        selectedLandlordId: Int,

        // Agent
        assignNewAgent: Boolean,
        newAName: String,
        newAEmail: String,
        newAPhone: String,
        newAUsername: String,
        newAPassword: String,
        selectedAgentId: Int,

        // Tenant
        assignNewTenant: Boolean,
        newTName: String,
        newTEmail: String,
        newTPhone: String,
        newTUsername: String,
        newTPassword: String,
        selectedTenantId: Int
    ) {
        viewModelScope.launch {
            var finalLandlordId = selectedLandlordId
            if (assignNewLandlord && newLName.isNotBlank() && newLEmail.isNotBlank()) {
                val user = User(
                    name = newLName,
                    role = "LANDLORD",
                    email = newLEmail,
                    phoneNumber = newLPhone,
                    isApproved = true,
                    username = if (newLUsername.isBlank()) newLName.lowercase().replace(" ", "") else newLUsername,
                    password = if (newLPassword.isBlank()) "password" else newLPassword
                )
                finalLandlordId = repository.insertUser(user).toInt()
            }

            var finalAgentId = selectedAgentId
            if (assignNewAgent && newAName.isNotBlank() && newAEmail.isNotBlank()) {
                val user = User(
                    name = newAName,
                    role = "AGENT",
                    email = newAEmail,
                    phoneNumber = newAPhone,
                    isApproved = true,
                    username = if (newAUsername.isBlank()) newAName.lowercase().replace(" ", "") else newAUsername,
                    password = if (newAPassword.isBlank()) "password" else newAPassword
                )
                finalAgentId = repository.insertUser(user).toInt()
            }

            var finalTenantId = selectedTenantId
            if (assignNewTenant && newTName.isNotBlank() && newTEmail.isNotBlank()) {
                val user = User(
                    name = newTName,
                    role = "TENANT",
                    email = newTEmail,
                    phoneNumber = newTPhone,
                    isApproved = true,
                    username = if (newTUsername.isBlank()) newTName.lowercase().replace(" ", "") else newTUsername,
                    password = if (newTPassword.isBlank()) "password" else newTPassword
                )
                finalTenantId = repository.insertUser(user).toInt()
            }

            repository.insertProperty(
                Property(
                    name = name,
                    address = address,
                    landlordId = finalLandlordId,
                    agentId = finalAgentId,
                    tenantId = finalTenantId,
                    rentAmount = rentAmount,
                    outstandingRent = rentAmount,
                    propertyType = propertyType,
                    unitsCount = unitsCount
                )
            )
        }
    }

    // Super Admin: Delete/Remove property asset
    fun deletePropertyDirectly(propertyId: Int) {
        viewModelScope.launch {
            repository.deleteProperty(propertyId)
        }
    }

    // Super Admin: Directly add fully approved user
    fun addUserDirectly(name: String, email: String, role: String, phone: String, username: String, password: String) {
        viewModelScope.launch {
            val finalUsername = if (username.isBlank()) name.lowercase().replace(" ", "") else username
            val finalPassword = if (password.isBlank()) "password" else password
            val user = User(
                name = name,
                role = role,
                email = email,
                phoneNumber = phone,
                isApproved = true,
                username = finalUsername,
                password = finalPassword
            )
            repository.insertUser(user)
        }
    }
}
