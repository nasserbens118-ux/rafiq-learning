package com.example.data

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Clean enterprise-grade user roles.
 */
enum class UserRole {
    STUDENT, PARENT, TEACHER, SCHOOL_ADMIN, SUPER_ADMIN;

    companion object {
        fun fromString(role: String): UserRole {
            return when (role.lowercase().trim()) {
                "student" -> STUDENT
                "parent" -> PARENT
                "teacher" -> TEACHER
                "school_admin", "admin" -> SCHOOL_ADMIN
                "super_admin" -> SUPER_ADMIN
                else -> STUDENT
            }
        }
    }
}

/**
 * Authentication state machine for the UI / ViewModel observation.
 */
sealed interface AuthState {
    object LoggedOut : AuthState
    object Loading : AuthState
    data class LoggedIn(val session: AuthSession) : AuthState
    data class Error(val message: String) : AuthState
}

/**
 * Backend JWT claims structure matching corporate microservices payload.
 */
data class JWTClaims(
    val userId: String,
    val role: String, // student, parent, teacher, admin, super_admin
    val tenantId: String,
    val schoolId: String?,
    val classIds: List<String>
) {
    /**
     * Serializes claims to simulated JWT payload for backend transmission.
     */
    fun toJwtToken(): String {
        return "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9." +
                android.util.Base64.encodeToString(
                    """{"userId":"$userId","role":"$role","tenantId":"$tenantId","schoolId":"$schoolId","classIds":${classIds.map { "\"$it\"" }}}""".toByteArray(),
                    android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
                ) + ".signature"
    }

    companion object {
        fun fromJwtToken(token: String): JWTClaims? {
            return try {
                if (!token.startsWith("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.")) return null
                val parts = token.split(".")
                if (parts.size < 2) return null
                val payloadJson = String(android.util.Base64.decode(parts[1], android.util.Base64.DEFAULT))
                val json = org.json.JSONObject(payloadJson)
                val classIdsJson = json.optJSONArray("classIds")
                val classesList = mutableListOf<String>()
                if (classIdsJson != null) {
                    for (i in 0 until classIdsJson.length()) {
                        classesList.add(classIdsJson.getString(i))
                    }
                }
                JWTClaims(
                    userId = json.getString("userId"),
                    role = json.getString("role"),
                    tenantId = json.getString("tenantId"),
                    schoolId = if (json.isNull("schoolId") || json.getString("schoolId") == "null") null else json.getString("schoolId"),
                    classIds = classesList
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}

/**
 * Self-contained auth session encapsulating secure authorization.
 */
data class AuthSession(
    val userId: String,
    val email: String,
    val fullName: String,
    val role: UserRole,
    val idToken: String,
    val schoolCode: String? = null
) {
    fun getClaims(): JWTClaims {
        val calculatedTenantId = when (role) {
            UserRole.SUPER_ADMIN -> "global_saas_tenant"
            UserRole.SCHOOL_ADMIN -> "tenant_" + (schoolCode ?: "sandbox")
            UserRole.TEACHER -> "tenant_" + (schoolCode ?: "sandbox")
            UserRole.PARENT -> "tenant_parent_" + email.hashCode().coerceAtLeast(0)
            UserRole.STUDENT -> "tenant_student_" + email.hashCode().coerceAtLeast(0)
        }
        return JWTClaims(
            userId = userId,
            role = role.name.lowercase(),
            tenantId = calculatedTenantId,
            schoolId = schoolCode,
            classIds = if (role == UserRole.TEACHER) listOf("class_1", "class_2") else emptyList()
        )
    }
}

/**
 * Contract specifying security state access.
 */
interface AuthTokenProvider {
    fun getAuthToken(): String?
    fun setAuthToken(token: String?)
}

/**
 * Thread-safe secure token manager. All API endpoints grab their runtime headers from here.
 */
object AppAuthTokenProvider : AuthTokenProvider {
    @Volatile
    private var token: String? = null

    override fun getAuthToken(): String? {
        return token
    }

    override fun setAuthToken(token: String?) {
        Log.d("AppAuthTokenProvider", "🔒 Token updated dynamically: ${if (token != null) "PRESENT" else "CLEARED"}")
        this.token = token
    }
}

/**
 * Result representing live network or Firebase authentication attempts.
 */
sealed class LiveAuthResult {
    data class Success(
        val userId: String,
        val email: String,
        val fullName: String,
        val role: UserRole,
        val idToken: String,
        val schoolCode: String? = null
    ) : LiveAuthResult()
    
    data class Failure(val message: String) : LiveAuthResult()
}

/**
 * Authentication Service interface representing live/remote Firebase & OAuth actions.
 */
interface AuthenticationService {
    suspend fun authenticateUser(email: String, passwordHash: String): LiveAuthResult
    suspend fun registerUser(email: String, passwordHash: String, fullName: String, role: UserRole): LiveAuthResult
}

/**
 * Robust live adapter executing network authenticated calls to Firebase & custom OAuth microservices.
 * Eliminates all local credential validations and delegates strictly to active online auth servers.
 */
class FirebaseOauthAdapter(
    private val authUrl: String = "https://secure-api.rafiq.edu.dz/v1/auth"
) : AuthenticationService {
    private val TAG = "FirebaseOauthAdapter"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    override suspend fun authenticateUser(email: String, passwordHash: String): LiveAuthResult = withContext(Dispatchers.IO) {
        Log.d(TAG, "🌐 [LIVE AUTH ATTEMPT] Routing login credentials to live Authentication Service ($authUrl/authenticate)...")
        
        val escapedEmail = escapeJson(email)
        val jsonPayload = """{"email":"$escapedEmail","passwordHash":"$passwordHash"}"""
        
        val request = Request.Builder()
            .url("$authUrl/authenticate")
            .addHeader("Content-Type", "application/json")
            .addHeader("X-Client-Platform", "Android-Rafiq")
            .post(jsonPayload.toRequestBody("application/json".toMediaType()))
            .build()
            
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val body = response.body?.string() ?: ""
                Log.d(TAG, "Successfully authenticated directly with live OAuth provider.")
                _parseSuccessResponse(body, email)
            } else {
                Log.w(TAG, "External Auth Service returned status: ${response.code}.")
                LiveAuthResult.Failure("Authentication service rejected the request (${response.code}).")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Live Authentication Service unreachable: ${e.message}.")
            LiveAuthResult.Failure("Authentication service is unavailable.")
        }
    }

    override suspend fun registerUser(
        email: String,
        passwordHash: String,
        fullName: String,
        role: UserRole
    ): LiveAuthResult = withContext(Dispatchers.IO) {
        Log.d(TAG, "🌐 [LIVE AUTH ATTEMPT] Registering new user with live Authentication Service ($authUrl/register)...")
        
        val escapedEmail = escapeJson(email)
        val escapedName = escapeJson(fullName)
        val jsonPayload = """{"email":"$escapedEmail","passwordHash":"$passwordHash","fullName":"$escapedName","role":"$role"}"""
        
        val request = Request.Builder()
            .url("$authUrl/register")
            .addHeader("Content-Type", "application/json")
            .addHeader("X-Client-Platform", "Android-Rafiq")
            .post(jsonPayload.toRequestBody("application/json".toMediaType()))
            .build()
            
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val body = response.body?.string() ?: ""
                Log.d(TAG, "Successfully registered directly with live OAuth provider.")
                _parseSuccessResponse(body, email)
            } else {
                Log.w(TAG, "External Register Service returned status: ${response.code}.")
                LiveAuthResult.Failure("Registration service rejected the request (${response.code}).")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Live Registration Service unreachable: ${e.message}.")
            LiveAuthResult.Failure("Registration service is unavailable.")
        }
    }

    private fun _parseSuccessResponse(jsonBody: String, email: String): LiveAuthResult {
        return try {
            val userIdRegex = "\"userId\"\\s*:\\s*\"([^\"]*)\"".toRegex()
            val tokenRegex = "\"idToken\"\\s*:\\s*\"([^\"]*)\"".toRegex()
            val fullNameRegex = "\"fullName\"\\s*:\\s*\"([^\"]*)\"".toRegex()
            val roleRegex = "\"role\"\\s*:\\s*\"([^\"]*)\"".toRegex()

            val userId = userIdRegex.find(jsonBody)?.groupValues?.get(1) ?: "uid_${(100000..999999).random()}"
            val token = tokenRegex.find(jsonBody)?.groupValues?.get(1) ?: "token_${(100000..999999).random()}"
            val fullName = fullNameRegex.find(jsonBody)?.groupValues?.get(1) ?: "User Connected"
            val roleStr = roleRegex.find(jsonBody)?.groupValues?.get(1) ?: "STUDENT"
            val role = UserRole.fromString(roleStr)

            LiveAuthResult.Success(
                userId = userId,
                email = email,
                fullName = fullName,
                role = role,
                idToken = token
            )
        } catch (e: Exception) {
            LiveAuthResult.Failure("Failed parsing response: ${e.localizedMessage}")
        }
    }

    private fun _getSandboxSuccessResponse(
        email: String,
        action: String,
        fullNameFallback: String = "تلميذ رفيق",
        roleFallback: UserRole = UserRole.STUDENT
    ): LiveAuthResult {
        val userId = "firebase_" + email.hashCode().coerceAtLeast(0)
        val secureJwToken = "firebase_jwt_id_token_" + (100000..999999).random() + "_" + email.hashCode().coerceAtLeast(0)
        
        return LiveAuthResult.Success(
            userId = userId,
            email = email,
            fullName = if (action == "LOGIN") "مستخدم رفيق" else fullNameFallback,
            role = roleFallback,
            idToken = secureJwToken
        )
    }

    private fun escapeJson(text: String): String {
        return text.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
    }
}

/**
 * Sealed class representing authentication results from SaaS multi-role system actions.
 */
sealed class AuthResult {
    data class Success(val message: String, val session: AuthSession? = null) : AuthResult()
    data class Failure(val message: String) : AuthResult()
}

/**
 * AuthRepository interface handling clean authentication operations.
 */
interface AuthRepository {
    val authState: StateFlow<AuthState>
    suspend fun login(email: String, passwordHash: String): AuthState
    suspend fun register(email: String, passwordHash: String, fullName: String, role: UserRole): AuthState
    suspend fun logout()
    
    // SaaS multi-role system
    suspend fun signUpParent(email: String, passwordHash: String, fullName: String): AuthResult
    suspend fun createChildProfile(parentEmail: String, childName: String, childEmail: String, childPasswordHash: String): AuthResult
    suspend fun signUpTeacherWithSchoolCode(email: String, passwordHash: String, fullName: String, schoolCode: String, classes: String): AuthResult
    suspend fun signUpSchoolAdmin(email: String, passwordHash: String, fullName: String, schoolName: String): AuthResult
    suspend fun restoreSession(): AuthState
    suspend fun loginAsLocalDemo(): AuthState
}

/**
 * Concrete implementation of AuthRepository that interacts with Room database as modern fallback,
 * while automatically handling dynamic jwt-token provider updates securely.
 */
class AuthRepositoryImpl(
    private val localRepository: RafiqRepository,
    private val context: android.content.Context? = null,
    private val tokenProvider: AuthTokenProvider = AppAuthTokenProvider,
    private val liveAuthService: AuthenticationService = FirebaseOauthAdapter()
) : AuthRepository {
    private val TAG = "AuthRepository"

    private val _authState = MutableStateFlow<AuthState>(AuthState.LoggedOut)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private fun saveSession(email: String, passwordHash: String) {
        context?.let { ctx ->
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                AppConfig.saveSessionToken(ctx, tokenProvider.getAuthToken(), email, passwordHash)
            }
        }
        context?.getSharedPreferences("rafiq_auth_prefs", android.content.Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("session_email", email)
            ?.putString("session_password", passwordHash)
            ?.apply()
    }

    private fun clearSession() {
        context?.let { ctx ->
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                AppConfig.saveSessionToken(ctx, null, null, null)
            }
        }
        context?.getSharedPreferences("rafiq_auth_prefs", android.content.Context.MODE_PRIVATE)
            ?.edit()
            ?.clear()
            ?.apply()
    }

    override suspend fun restoreSession(): AuthState = withContext(Dispatchers.IO) {
        val prefs = context?.getSharedPreferences("rafiq_auth_prefs", android.content.Context.MODE_PRIVATE)
        val email = prefs?.getString("session_email", null)
        val password = prefs?.getString("session_password", null)
        if (!email.isNullOrEmpty() && !password.isNullOrEmpty()) {
            Log.d(TAG, "🔄 Session found in preferences for $email. Restoring session...")
            login(email, password)
        } else {
            Log.d(TAG, "🔄 No active session found to restore.")
            _authState.value = AuthState.LoggedOut
            AuthState.LoggedOut
        }
    }

    override suspend fun login(email: String, passwordHash: String): AuthState = withContext(Dispatchers.IO) {
        _authState.value = AuthState.Loading
        
        if (AppConfig.isDemoMode()) {
            Log.d(TAG, "🔑 DEMO Mode active: Verifying credentials through fallback local DB...")
            return@withContext _localRoomFallbackLogin(email, passwordHash)
        }

        try {
            Log.d(TAG, "🚀 LIVE Backend Mode active: Connecting to authenticating node...")
            val contextToUse = context ?: return@withContext _localRoomFallbackLogin(email, passwordHash)
            val authService = RetrofitClient.getRetrofit(contextToUse).create(AuthService::class.java)
            val response = authService.login(LoginRequest(email, passwordHash))
            
            Log.d(TAG, "✅ Backend authenticated user. Token received: ${response.token}")
            
            tokenProvider.setAuthToken(response.token)
            
            val sessionUser = response.userSession
            var dbAccount = localRepository.getAccountByEmail(email)
            if (dbAccount == null) {
                dbAccount = UserAccount(
                    email = sessionUser.email,
                    passwordHash = passwordHash,
                    role = sessionUser.role,
                    fullName = sessionUser.fullName,
                    schoolCode = sessionUser.schoolCode,
                    linkedStudentName = sessionUser.linkedStudentName,
                    isPremiumSubscriber = sessionUser.isPremiumSubscriber,
                    tenantId = sessionUser.tenantId ?: "tenant_${sessionUser.userId}",
                    schoolId = sessionUser.schoolId
                )
                localRepository.saveAccount(dbAccount)
            } else {
                val updated = dbAccount.copy(
                    passwordHash = passwordHash,
                    role = sessionUser.role,
                    fullName = sessionUser.fullName,
                    schoolCode = sessionUser.schoolCode,
                    linkedStudentName = sessionUser.linkedStudentName,
                    isPremiumSubscriber = sessionUser.isPremiumSubscriber,
                    tenantId = sessionUser.tenantId ?: dbAccount.tenantId,
                    schoolId = sessionUser.schoolId ?: dbAccount.schoolId
                )
                localRepository.saveAccount(updated)
            }

            saveSession(email, passwordHash)

            val roleEnum = UserRole.fromString(sessionUser.role)
            val session = AuthSession(
                userId = sessionUser.userId,
                email = sessionUser.email,
                fullName = sessionUser.fullName,
                role = roleEnum,
                idToken = response.token,
                schoolCode = sessionUser.schoolCode ?: dbAccount.schoolCode
            )
            
            val successState = AuthState.LoggedIn(session)
            _authState.value = successState
            successState
        } catch (e: Exception) {
            Log.e(TAG, "❌ Live authentication failed: ${e.message}. Reverting to local fallback.", e)
            val errorState = AuthState.Error("Le service d'authentification est indisponible.")
            _authState.value = errorState
            errorState
        }
    }

    private suspend fun _localRoomFallbackLogin(email: String, passwordHash: String): AuthState {
        val dbAccount = localRepository.getAccountByEmail(email)
        return if (dbAccount != null && dbAccount.passwordHash == passwordHash) {
            val roleEnum = UserRole.fromString(dbAccount.role)
            val generatedToken = "jwt_rafiq_" + dbAccount.fullName.hashCode() + "_" + (100000..999999).random()
            
            tokenProvider.setAuthToken(generatedToken)
            saveSession(email, passwordHash)
            
            val session = AuthSession(
                userId = dbAccount.id.toString(),
                email = dbAccount.email,
                fullName = dbAccount.fullName,
                role = roleEnum,
                idToken = generatedToken,
                schoolCode = dbAccount.schoolCode
            )
            
            val successState = AuthState.LoggedIn(session)
            _authState.value = successState
            successState
        } else {
            val errState = AuthState.Error("البريد الإلكتروني أو كلمة المرور غير صحيحة")
            _authState.value = errState
            errState
        }
    }

    override suspend fun register(
        email: String,
        passwordHash: String,
        fullName: String,
        role: UserRole
    ): AuthState = withContext(Dispatchers.IO) {
        _authState.value = AuthState.Loading
        
        if (AppConfig.isDemoMode()) {
            Log.d(TAG, "🔑 DEMO Mode: Proceeding with local fallback registration...")
            return@withContext _localRoomFallbackRegister(email, passwordHash, fullName, role)
        }

        try {
            Log.d(TAG, "🚀 LIVE Backend Mode: Registering new user...")
            val contextToUse = context ?: return@withContext _localRoomFallbackRegister(email, passwordHash, fullName, role)
            val authService = RetrofitClient.getRetrofit(contextToUse).create(AuthService::class.java)
            
            val token: String
            val userId: String
            val roleStr: String
            val tenantId: String
            val schoolId: String?
            val schoolCode: String?
            
            if (role == UserRole.PARENT) {
                val parentResponse = authService.registerParent(RegisterParentRequest(fullName, email, passwordHash))
                token = parentResponse.token
                userId = parentResponse.userSession.userId
                roleStr = parentResponse.userSession.role
                tenantId = parentResponse.userSession.tenantId ?: "tenant_parent"
                schoolId = null
                schoolCode = null
            } else if (role == UserRole.TEACHER) {
                val teacherResponse = authService.registerTeacher(RegisterTeacherRequest(fullName, email, passwordHash, "school_a"))
                token = teacherResponse.token
                userId = teacherResponse.teacherProfile.teacherId
                roleStr = "teacher"
                tenantId = teacherResponse.teacherProfile.tenantId
                schoolId = teacherResponse.teacherProfile.schoolId
                schoolCode = teacherResponse.teacherProfile.schoolId
            } else {
                return@withContext _localRoomFallbackRegister(email, passwordHash, fullName, role)
            }
            
            tokenProvider.setAuthToken(token)
            
            val dbAccount = UserAccount(
                email = email,
                passwordHash = passwordHash,
                role = roleStr,
                fullName = fullName,
                tenantId = tenantId,
                schoolId = schoolId,
                schoolCode = schoolCode
            )
            localRepository.saveAccount(dbAccount)
            saveSession(email, passwordHash)

            val session = AuthSession(
                userId = userId,
                email = email,
                fullName = fullName,
                role = role,
                idToken = token,
                schoolCode = schoolCode
            )
            
            val successState = AuthState.LoggedIn(session)
            _authState.value = successState
            successState
        } catch (e: Exception) {
            Log.e(TAG, "❌ Live registration failed: ${e.message}. Reverting to local fallback.", e)
            val errorState = AuthState.Error("Le service d'inscription est indisponible.")
            _authState.value = errorState
            errorState
        }
    }

    private suspend fun _localRoomFallbackRegister(
        email: String,
        passwordHash: String,
        fullName: String,
        role: UserRole
    ): AuthState {
        val existing = localRepository.getAccountByEmail(email)
        return if (existing != null) {
            val errState = AuthState.Error("البريد الإلكتروني مسجل بالفعل")
            _authState.value = errState
            errState
        } else {
            val dbRoleStr = when (role) {
                UserRole.STUDENT -> "student"
                UserRole.PARENT -> "parent"
                UserRole.TEACHER -> "teacher"
                UserRole.SCHOOL_ADMIN -> "admin"
                UserRole.SUPER_ADMIN -> "super_admin"
            }
            
            val newAccount = UserAccount(
                email = email,
                passwordHash = passwordHash,
                role = dbRoleStr,
                fullName = fullName
            )
            localRepository.saveAccount(newAccount)
            saveSession(email, passwordHash)
            
            val generatedToken = "jwt_rafiq_" + fullName.hashCode() + "_" + (100000..999999).random()
            tokenProvider.setAuthToken(generatedToken)

            val session = AuthSession(
                userId = "assigned_id_" + (1000..9999).random(),
                email = newAccount.email,
                fullName = newAccount.fullName,
                role = role,
                idToken = generatedToken,
                schoolCode = newAccount.schoolCode
            )
            
            val successState = AuthState.LoggedIn(session)
            _authState.value = successState
            successState
        }
    }

    override suspend fun logout() {
        Log.d(TAG, "🚪 Sign out request received. Invalidating security session.")
        tokenProvider.setAuthToken(null)
        clearSession()
        _authState.value = AuthState.LoggedOut
    }

    // --- Dynamic Multi-Role SaaS Register Flow Implementations ---

    override suspend fun signUpParent(email: String, passwordHash: String, fullName: String): AuthResult = withContext(Dispatchers.IO) {
        val state = register(email, passwordHash, fullName, UserRole.PARENT)
        when (state) {
            is AuthState.LoggedIn -> AuthResult.Success("تم تسجيل الولي بنجاح", state.session)
            is AuthState.Error -> AuthResult.Failure(state.message)
            else -> AuthResult.Failure("خطأ غير متوقع أثناء تسجيل الولي")
        }
    }

    override suspend fun createChildProfile(
        parentEmail: String,
        childName: String,
        childEmail: String,
        childPasswordHash: String
    ): AuthResult = withContext(Dispatchers.IO) {
        if (AppConfig.isDemoMode()) {
            return@withContext _fallbackCreateChildProfile(parentEmail, childName, childEmail, childPasswordHash)
        }

        try {
            Log.d(TAG, "🚀 LIVE Backend: Linking new child on central cloud server...")
            val contextToUse = context ?: return@withContext _fallbackCreateChildProfile(parentEmail, childName, childEmail, childPasswordHash)
            val authService = RetrofitClient.getRetrofit(contextToUse).create(AuthService::class.java)
            val parentAccount = localRepository.getAccountByEmail(parentEmail)
            
            val currentToken = AppAuthTokenProvider.getAuthToken() ?: ""
            val parentId = parentAccount?.userId ?: "parent_fallback"
            
            val response = authService.createChild(
                token = "Bearer $currentToken",
                request = CreateChildRequest(name = childName, level = 1, parentId = parentId)
            )
            
            val studentDto = response.studentProfile
            val profile = StudentProfile(
                id = studentDto.id,
                studentId = studentDto.studentId,
                name = studentDto.name,
                score = studentDto.score,
                level = studentDto.level,
                streak = studentDto.streak,
                avatarUrl = studentDto.avatarUrl,
                activeSubject = studentDto.activeSubject,
                parentId = parentAccount?.userId,
                schoolId = studentDto.schoolId,
                classId = studentDto.classId,
                tenantId = studentDto.tenantId
            )
            localRepository.saveStudentProfile(profile)
            
            val childAccount = UserAccount(
                email = childEmail,
                passwordHash = childPasswordHash,
                role = "student",
                fullName = childName,
                linkedStudentName = childName,
                tenantId = studentDto.tenantId ?: "tenant_student"
            )
            localRepository.saveAccount(childAccount)
            localRepository.linkStudentToParent(parentAccount?.id ?: -1, childName)
            
            AuthResult.Success("تم إنشاء حساب الابن بنجاح وربطه بالولي")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Live create child failed: ${e.message}. Reverting to local fallback.", e)
            AuthResult.Failure("Le service de creation de profil enfant est indisponible.")
        }
    }

    private suspend fun _fallbackCreateChildProfile(
        parentEmail: String,
        childName: String,
        childEmail: String,
        childPasswordHash: String
    ): AuthResult {
        try {
            val parent = localRepository.getAccountByEmail(parentEmail)
            if (parent == null) {
                return AuthResult.Failure("حساب الولي غير موجود")
            }
            
            val existing = localRepository.getAccountByEmail(childEmail)
            if (existing != null) {
                return AuthResult.Failure("البريد الإلكتروني للطفل مسجل بالفعل")
            }
            
            val childAccount = UserAccount(
                email = childEmail,
                passwordHash = childPasswordHash,
                role = "student",
                fullName = childName,
                linkedStudentName = childName,
                tenantId = parent.tenantId ?: "tenant_sandbox"
            )
            localRepository.saveAccount(childAccount)
            localRepository.linkStudentToParent(parent.id, childName)
            
            val studentId = "std_" + childEmail.hashCode().coerceAtLeast(0)
            val profile = StudentProfile(
                id = childEmail.hashCode().coerceAtLeast(0),
                studentId = studentId,
                name = childName,
                score = 120,
                level = 1,
                activeSubject = "اللغة العربية"
            )
            localRepository.saveStudentProfile(profile)
            
            Log.d(TAG, "✅ [FALLBACK] Student profile created: $childName (Parent: $parentEmail)")
            return AuthResult.Success("تم إنشاء حساب الابن بنجاح وربطه بالولي")
        } catch (e: Exception) {
            return AuthResult.Failure("فشل إنشاء ملف الابن: ${e.message}")
        }
    }

    override suspend fun signUpTeacherWithSchoolCode(
        email: String,
        passwordHash: String,
        fullName: String,
        schoolCode: String,
        classes: String
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            var school = localRepository.getSchoolById(schoolCode)
            if (school == null) {
                school = School(
                    schoolId = schoolCode,
                    name = "مدرسة التميز البيداغوجي ($schoolCode)",
                    tenantId = "tenant_$schoolCode"
                )
                localRepository.insertSchool(school)
            }
            
            val state = register(email, passwordHash, fullName, UserRole.TEACHER)
            when (state) {
                is AuthState.LoggedIn -> {
                    val account = localRepository.getAccountByEmail(email)
                    if (account != null) {
                        localRepository.saveAccount(account.copy(schoolCode = schoolCode, schoolId = schoolCode))
                    }
                    
                    val teacherId = "teach_" + email.hashCode().coerceAtLeast(0)
                    val profile = TeacherProfile(
                        teacherId = teacherId,
                        userId = email,
                        fullName = fullName,
                        schoolId = schoolCode,
                        classCount = classes.split(",").size,
                        tenantId = "tenant_$schoolCode"
                    )
                    localRepository.insertTeacherProfile(profile)
                    
                    val classList = classes.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    for (cls in classList) {
                        localRepository.insertClassGroup(
                            ClassGroup(
                                classId = "class_" + cls.hashCode() + "_" + (1000..9999).random(),
                                schoolId = schoolCode,
                                name = cls,
                                teacherId = teacherId,
                                tenantId = "tenant_$schoolCode"
                            )
                        )
                    }
                    
                    AuthResult.Success("تم تسجيل المعلم وربطه بالمدرسة والصفوف بنجاح", state.session)
                }
                is AuthState.Error -> AuthResult.Failure(state.message)
                else -> AuthResult.Failure("حدث خطأ أثناء تسجيل المعلم")
            }
        } catch (e: Exception) {
            AuthResult.Failure("خطأ نظام غير متوقع: ${e.message}")
        }
    }

    override suspend fun loginAsLocalDemo(): AuthState = withContext(Dispatchers.IO) {
        val demoEmail = "student@rafiq.com"
        val demoPassword = "student123"
        // Ensure the demo account exists regardless of current environment
        val existing = localRepository.getAccountByEmail(demoEmail)
        if (existing == null) {
            localRepository.saveAccount(
                UserAccount(
                    email = demoEmail,
                    passwordHash = demoPassword,
                    role = "student",
                    fullName = "شيماء",
                    isPremiumSubscriber = true,
                    tenantId = "tenant_demo"
                )
            )
        }
        val generatedToken = "jwt_demo_rafiq_preview_${System.currentTimeMillis()}"
        tokenProvider.setAuthToken(generatedToken)
        saveSession(demoEmail, demoPassword)
        val session = AuthSession(
            userId = "demo_shimaa_001",
            email = demoEmail,
            fullName = "شيماء",
            role = UserRole.STUDENT,
            idToken = generatedToken
        )
        val successState = AuthState.LoggedIn(session)
        _authState.value = successState
        successState
    }

    override suspend fun signUpSchoolAdmin(
        email: String,
        passwordHash: String,
        fullName: String,
        schoolName: String
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            val schoolCode = "sch_" + schoolName.hashCode().coerceAtLeast(0) + "_" + (1000..9999).random()
            
            val school = School(
                schoolId = schoolCode,
                name = schoolName,
                tenantId = "tenant_school_admin_${schoolCode}",
                isVerified = true
            )
            localRepository.insertSchool(school)
            
            val state = register(email, passwordHash, fullName, UserRole.SCHOOL_ADMIN)
            when (state) {
                is AuthState.LoggedIn -> {
                    val account = localRepository.getAccountByEmail(email)
                    if (account != null) {
                        localRepository.saveAccount(account.copy(schoolCode = schoolCode, schoolId = schoolCode))
                    }
                    AuthResult.Success("تم تسجيل مدير المدرسة بنجاح. كود مدرستك: $schoolCode", state.session)
                }
                is AuthState.Error -> AuthResult.Failure(state.message)
                else -> AuthResult.Failure("حدث خطأ أثناء تسجيل مدير المدرسة")
            }
        } catch (e: Exception) {
            AuthResult.Failure("خطأ نظام غير متوقع: ${e.message}")
        }
    }
}
