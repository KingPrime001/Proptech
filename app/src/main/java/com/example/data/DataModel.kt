package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val role: String, // "LANDLORD", "TENANT", "AGENT", "SUPER_ADMIN"
    val email: String,
    val phoneNumber: String,
    val isChatEnabled: Boolean = true, // Agent can toggle tenant chat permission
    val gender: String = "Male",
    val workAddress: String = "Not Specified",
    val tenancyPeriod: String = "12 Months",
    val amountPaidPeriod: Double = 0.0,
    val isApproved: Boolean = true,
    val leaseEndTimestamp: Long = 0L,
    val username: String = "",
    val password: String = ""
)

@Entity(tableName = "properties")
data class Property(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val address: String,
    val landlordId: Int,
    val agentId: Int,
    val tenantId: Int,
    val rentAmount: Double,
    val outstandingRent: Double,
    val managementFeePercentage: Double = 0.0,
    val propertyType: String = "Residential",
    val unitsCount: Int = 1
)

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyId: Int,
    val tenantId: Int,
    val title: String,
    val description: String,
    val category: String, // "Plumbing", "Electrical", "Structural", "Appliance", "Gardening", "Other"
    val status: String, // "PENDING", "IN_PROGRESS", "RESOLVED"
    val timestamp: Long = System.currentTimeMillis(),
    val attachmentUrl: String? = null
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyId: Int,
    val tenantId: Int,
    val amount: Double,
    val pushedToLandlordAmount: Double = 0.0,
    val isDisbursed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val reference: String,
    val paymentMethod: String,
    val status: String // "SUCCESS", "PENDING"
)

@Entity(tableName = "guest_access")
data class GuestAccess(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyId: Int,
    val tenantId: Int,
    val guestName: String,
    val purpose: String,
    val passcode: String,
    val validFrom: Long,
    val validUntil: Long,
    val status: String // "ACTIVE", "EXPIRED", "REVOKED"
)

@Entity(tableName = "chats")
data class Chat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: Int,
    val receiverId: Int,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val senderRole: String
)

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: Int,
    val receiverId: Int, // Can be user or -1 for broadcast
    val title: String,
    val message: String,
    val type: String, // "DEMAND_NOTICE", "PAY_RES_DEMAND", "LANDLORD_NOTICE", "SYSTEM_ANN"
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // "PENDING", "ACCEPTED", "RESOLVED", "DISMISSED"
    val linkedAmount: Double = 0.0
)

@Dao
interface PropertyDao {
    // Users
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersDirect(): List<User>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?

    @Query("UPDATE users SET isChatEnabled = :enabled WHERE id = :id")
    suspend fun setUserChatPermission(id: Int, enabled: Boolean)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUserById(id: Int)

    @Query("DELETE FROM properties WHERE id = :id")
    suspend fun deletePropertyById(id: Int)

    @Query("UPDATE properties SET tenantId = 0 WHERE tenantId = :tenantId")
    suspend fun resetPropertyTenant(tenantId: Int)

    // Properties
    @Query("SELECT * FROM properties")
    fun getAllProperties(): Flow<List<Property>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: Property): Long

    @Query("SELECT * FROM properties WHERE tenantId = :tenantId")
    fun getPropertiesByTenant(tenantId: Int): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE landlordId = :landlordId")
    fun getPropertiesByLandlord(landlordId: Int): Flow<List<Property>>

    // Custom Query matching landlordId parameter
    @Query("SELECT * FROM properties WHERE landlordId = :landlordId")
    fun getPropertiesByLandlordId(landlordId: Int): Flow<List<Property>>

    @Query("UPDATE properties SET outstandingRent = :newRent WHERE id = :id")
    suspend fun updateOutstandingRent(id: Int, newRent: Double)

    @Query("UPDATE properties SET tenantId = :tenantId, outstandingRent = rentAmount WHERE id = :id")
    suspend fun assignTenantToProperty(id: Int, tenantId: Int)

    // Complaints
    @Query("SELECT * FROM complaints ORDER BY timestamp DESC")
    fun getAllComplaints(): Flow<List<Complaint>>

    @Query("SELECT * FROM complaints WHERE tenantId = :tenantId ORDER BY timestamp DESC")
    fun getComplaintsByTenant(tenantId: Int): Flow<List<Complaint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: Complaint): Long

    @Query("UPDATE complaints SET status = :status WHERE id = :id")
    suspend fun updateComplaintStatus(id: Int, status: String)

    // Payments
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE tenantId = :tenantId ORDER BY timestamp DESC")
    fun getPaymentsByTenant(tenantId: Int): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long

    @Query("UPDATE payments SET isDisbursed = 1, pushedToLandlordAmount = :pushedAmount WHERE id = :id")
    suspend fun markPaymentDisbursed(id: Int, pushedAmount: Double)

    // Guest Access
    @Query("SELECT * FROM guest_access WHERE tenantId = :tenantId ORDER BY validFrom DESC")
    fun getGuestsByTenant(tenantId: Int): Flow<List<GuestAccess>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuestAccess(guest: GuestAccess): Long

    @Query("UPDATE guest_access SET status = :status WHERE id = :id")
    suspend fun updateGuestStatus(id: Int, status: String)

    // Chats
    @Query("SELECT * FROM chats ORDER BY timestamp ASC")
    fun getAllChats(): Flow<List<Chat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: Chat): Long

    // Notices
    @Query("SELECT * FROM notices ORDER BY timestamp DESC")
    fun getAllNotices(): Flow<List<Notice>>

    @Query("SELECT * FROM notices WHERE receiverId = :receiverId OR receiverId = -1 ORDER BY timestamp DESC")
    fun getNoticesForUser(receiverId: Int): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice): Long

    @Query("UPDATE notices SET status = :status WHERE id = :id")
    suspend fun updateNoticeStatus(id: Int, status: String)
}

@Database(
    entities = [
        User::class,
        Property::class,
        Complaint::class,
        Payment::class,
        GuestAccess::class,
        Chat::class,
        Notice::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun propertyDao(): PropertyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "propease_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class PropertyRepository(private val propertyDao: PropertyDao) {
    val allUsers: Flow<List<User>> = propertyDao.getAllUsers()
    suspend fun getAllUsersDirect() = propertyDao.getAllUsersDirect()
    val allProperties: Flow<List<Property>> = propertyDao.getAllProperties()
    val allComplaints: Flow<List<Complaint>> = propertyDao.getAllComplaints()
    val allPayments: Flow<List<Payment>> = propertyDao.getAllPayments()
    val allChats: Flow<List<Chat>> = propertyDao.getAllChats()
    val allNotices: Flow<List<Notice>> = propertyDao.getAllNotices()

    fun getPropertiesByTenant(tenantId: Int) = propertyDao.getPropertiesByTenant(tenantId)
    fun getPropertiesByLandlord(landlordId: Int) = propertyDao.getPropertiesByLandlordId(landlordId)
    fun getComplaintsByTenant(tenantId: Int) = propertyDao.getComplaintsByTenant(tenantId)
    fun getPaymentsByTenant(tenantId: Int) = propertyDao.getPaymentsByTenant(tenantId)
    fun getGuestsByTenant(tenantId: Int) = propertyDao.getGuestsByTenant(tenantId)
    fun getNoticesForUser(userId: Int) = propertyDao.getNoticesForUser(userId)

    suspend fun insertUser(user: User) = propertyDao.insertUser(user)
    suspend fun getUserById(id: Int) = propertyDao.getUserById(id)
    suspend fun setUserChatPermission(id: Int, enabled: Boolean) = propertyDao.setUserChatPermission(id, enabled)
    suspend fun deleteUser(id: Int) {
        propertyDao.deleteUserById(id)
        propertyDao.resetPropertyTenant(id)
    }
    
    suspend fun deleteProperty(id: Int) {
        propertyDao.deletePropertyById(id)
    }
    
    suspend fun insertProperty(property: Property) = propertyDao.insertProperty(property)
    suspend fun updateOutstandingRent(id: Int, newRent: Double) = propertyDao.updateOutstandingRent(id, newRent)
    suspend fun assignTenantToProperty(id: Int, tenantId: Int) = propertyDao.assignTenantToProperty(id, tenantId)

    suspend fun insertComplaint(complaint: Complaint) = propertyDao.insertComplaint(complaint)
    suspend fun updateComplaintStatus(id: Int, status: String) = propertyDao.updateComplaintStatus(id, status)

    suspend fun insertPayment(payment: Payment) = propertyDao.insertPayment(payment)
    suspend fun disbursePayment(paymentId: Int, pushedAmount: Double) = propertyDao.markPaymentDisbursed(paymentId, pushedAmount)

    suspend fun insertGuestAccess(guest: GuestAccess) = propertyDao.insertGuestAccess(guest)
    suspend fun updateGuestStatus(id: Int, status: String) = propertyDao.updateGuestStatus(id, status)

    suspend fun insertChat(chat: Chat) = propertyDao.insertChat(chat)

    suspend fun insertNotice(notice: Notice) = propertyDao.insertNotice(notice)
    suspend fun updateNoticeStatus(id: Int, status: String) = propertyDao.updateNoticeStatus(id, status)

    suspend fun seedMockDataIfEmpty() {
        // We look at users
        val users = propertyDao.getAllUsersDirect()
        if (users.isEmpty()) {
            // Let's seed users
            val superAdminId = propertyDao.insertUser(
                User(name = "Super Admin", role = "SUPER_ADMIN", email = "admin@propease.com", phoneNumber = "+1 500-ADMIN", isApproved = true, username = "admin", password = "password")
            ).toInt()

            val managerId = propertyDao.insertUser(
                User(name = "Marcus Vance", role = "AGENT", email = "marcus@propease.com", phoneNumber = "+1 555-0192", username = "marcus", password = "password")
            ).toInt()
            
            val landlordId = propertyDao.insertUser(
                User(name = "Chief Johnson", role = "LANDLORD", email = "johnson@propease.com", phoneNumber = "+1 555-0481", username = "johnson", password = "password")
            ).toInt()
            
            val tenantId = propertyDao.insertUser(
                User(
                    name = "Alex Rivera",
                    role = "TENANT",
                    email = "alex@propease.com",
                    phoneNumber = "+1 555-0812",
                    isChatEnabled = true,
                    gender = "Male",
                    workAddress = "Suite 404, Tech Hub, Sector 9",
                    tenancyPeriod = "12 Months (Jan - Dec)",
                    amountPaidPeriod = 1450.0,
                    leaseEndTimestamp = System.currentTimeMillis() + 184 * 24 * 60 * 60 * 1000L, // ~184 days left (week before 6 months)
                    username = "alex",
                    password = "password"
                )
            ).toInt()

            val tenant2Id = propertyDao.insertUser(
                User(
                    name = "Sarah Jenkins",
                    role = "TENANT",
                    email = "sarah@propease.com",
                    phoneNumber = "+1 555-0248",
                    isChatEnabled = true,
                    gender = "Female",
                    workAddress = "Mercy General Hospital, Sector 2",
                    tenancyPeriod = "6 Months (Mar - Aug)",
                    amountPaidPeriod = 2800.0,
                    leaseEndTimestamp = System.currentTimeMillis() + 93 * 24 * 60 * 60 * 1000L, // ~93 days left (week before 3 months)
                    username = "sarah",
                    password = "password"
                )
            ).toInt()

            val tenant3Id = propertyDao.insertUser(
                User(
                    name = "Timothy Cole",
                    role = "TENANT",
                    email = "timothy@propease.com",
                    phoneNumber = "+1 555-0994",
                    isChatEnabled = true,
                    gender = "Male",
                    workAddress = "Mainland Tech Hub, Suite 12",
                    tenancyPeriod = "9 Months (Apr - Dec)",
                    amountPaidPeriod = 2100.0,
                    leaseEndTimestamp = System.currentTimeMillis() + 120 * 24 * 60 * 60 * 1000L, // ~120 days left
                    username = "timothy",
                    password = "password"
                )
            ).toInt()

            // Seed property
            val propId1 = propertyDao.insertProperty(
                Property(
                    name = "Greenwood Apartments #104",
                    address = "424 Oakwood Ave, Sector 4",
                    landlordId = landlordId,
                    agentId = managerId,
                    tenantId = tenantId,
                    rentAmount = 1450.0,
                    outstandingRent = 1450.0,
                    managementFeePercentage = 10.0,
                    propertyType = "Residential",
                    unitsCount = 4
                )
            ).toInt()

            val propId2 = propertyDao.insertProperty(
                Property(
                    name = "Willow Heights Villa",
                    address = "12 Maple Drive, Crescent Valley",
                    landlordId = landlordId,
                    agentId = managerId,
                    tenantId = tenant2Id, // Assigned to Sarah
                    rentAmount = 3200.0,
                    outstandingRent = 0.0,
                    managementFeePercentage = 8.0,
                    propertyType = "Commercial",
                    unitsCount = 12
                )
            ).toInt()

            // Seed some default payments for rent history dashboards
            propertyDao.insertPayment(
                Payment(
                    propertyId = propId1,
                    tenantId = tenantId,
                    amount = 1450.0,
                    reference = "TXN-987654321",
                    paymentMethod = "Bank Transfer",
                    status = "SUCCESS",
                    timestamp = System.currentTimeMillis() - 15 * 24 * 60 * 60 * 1000L // 15 days ago
                )
            )

            propertyDao.insertPayment(
                Payment(
                    propertyId = propId1,
                    tenantId = tenant2Id,
                    amount = 2800.0,
                    reference = "TXN-11223344",
                    paymentMethod = "Credit Card",
                    status = "SUCCESS",
                    timestamp = System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000L // 5 days ago
                )
            )

            // Seed some default notices
            propertyDao.insertNotice(
                Notice(
                    senderId = landlordId,
                    receiverId = managerId,
                    title = "Notice from Chief Johnson",
                    message = "Let us make sure the Q2 maintenance on Greenwood #104 gets completed before rainy season.",
                    type = "LANDLORD_NOTICE",
                    status = "PENDING"
                )
            )

            // Seed default chat messages to make it look alive
            propertyDao.insertChat(
                Chat(senderId = tenantId, receiverId = managerId, message = "Hi Marcus, I have a quick question about the kitchen pipe leaking. Can you check?", senderRole = "TENANT")
            )
            val responseTimestamp = System.currentTimeMillis() + 50000000 // delayed slightly for visual history
            propertyDao.insertChat(
                Chat(senderId = managerId, receiverId = tenantId, message = "Sure Alex! Please submit a maintenance complaint in the app so we can raise a plumbing tickets.", senderRole = "AGENT")
            )
        }
    }
}
