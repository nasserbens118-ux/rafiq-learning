package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.RafiqViewModel
import com.example.ui.components.BrandFooter

@Composable
fun RoleSelectChip(
    label: String,
    id: String,
    activeRole: String,
    onClick: (String) -> Unit
) {
    val isActive = activeRole == id
    FilterChip(
        selected = isActive,
        onClick = { onClick(id) },
        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFF4511E),
            selectedLabelColor = Color.White
        )
    )
}

@Composable
fun LoginCard(
    viewModel: RafiqViewModel,
    authError: String?,
    isCloudSyncing: Boolean,
    preselectedRole: String,
    onBackToRoles: () -> Unit,
    modifier: Modifier = Modifier,
    onPrivacyClick: () -> Unit = {}
) {
    var isSignUpMode by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    
    val initialEmail = when (preselectedRole) {
        "student" -> "student@rafiq.com"
        "parent" -> "parent@rafiq.com"
        "teacher" -> "teacher@rafiq.com"
        "admin" -> "admin@rafiq.com"
        "super_admin" -> "super@rafiq.com"
        else -> ""
    }
    val initialPassword = when (preselectedRole) {
        "student" -> "student123"
        "parent" -> "parent123"
        "teacher" -> "teacher123"
        "admin" -> "admin123"
        "super_admin" -> "admin123"
        else -> ""
    }
    
    var email by remember(preselectedRole) { mutableStateOf(initialEmail) }
    var password by remember(preselectedRole) { mutableStateOf(initialPassword) }
    var fullName by remember { mutableStateOf("") }
    var selectedRole by remember(preselectedRole) { mutableStateOf(preselectedRole) }
    
    // Role-specific signup states
    var teacherSchoolCode by remember { mutableStateOf("") }
    var teacherClasses by remember { mutableStateOf("") }
    var schoolNameField by remember { mutableStateOf("") }

    val roleColor = when (selectedRole) {
        "student" -> Color(0xFFF4511E)
        "parent" -> Color(0xFF0D9488)
        "teacher" -> Color(0xFF7C3AED)
        "admin" -> Color(0xFF15803D)
        "super_admin" -> Color(0xFF37474F)
        else -> Color(0xFFF4511E)
    }

    val roleTitle = when (selectedRole) {
        "student" -> "تلميذ"
        "parent" -> "ولي أمر"
        "teacher" -> "معلم"
        "admin" -> "مدرسة أو مركز دعم"
        "super_admin" -> "المدير العام للمنصة SaaS"
        else -> "مستخدم"
    }

    val roleIcon = when (selectedRole) {
        "student" -> Icons.Filled.Face
        "parent" -> Icons.Filled.Favorite
        "teacher" -> Icons.Filled.Star
        "admin" -> Icons.Filled.Home
        "super_admin" -> Icons.Filled.Settings
        else -> Icons.Filled.Person
    }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Text(
                    text = "استعادة كلمة المرور 🔑",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D1006),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "تمت محاكاة إرسال رابط استعادة كلمة المرور بنجاح إلى البريد الإلكتروني التالي:",
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (email.isNotEmpty()) email else "user@example.com",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = roleColor,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showForgotPasswordDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = roleColor)
                ) {
                    Text("حسناً", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("auth_saas_container_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFFFDECE7), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Star Logo",
                            tint = Color(0xFFF4511E),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "رَفِيق التعلّم الذكي 🎓",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2D1006)
                    )
                    Text(
                        text = "منظومة SaaS متكاملة للتفريد البيداغوجي ومتابعة الأداء",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("role_indicator_badge"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = roleColor.copy(alpha = 0.08f)),
                border = BorderStroke(1.1.dp, roleColor.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onBackToRoles,
                        modifier = Modifier.testTag("change_role_link"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "تغيير الصفة 🔄",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = roleColor
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "أنت تسجّل بصفة: $roleTitle",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(roleColor.copy(alpha = 0.2f), CircleShape)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = roleIcon,
                                contentDescription = roleTitle,
                                tint = roleColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (authError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = authError,
                        color = Color(0xFFC62828),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }

            if (isSignUpMode) {
                when (selectedRole) {
                    "student" -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9DB)),
                            border = BorderStroke(1.2.dp, Color(0xFFFEEA8B)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "تنبيه خاص بحماية الأطفال 👦",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFF856404)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "Warning",
                                        tint = Color(0xFFB7791F),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "لا يمكن إنشاء حساب طفل إلا من خلال حساب الولي.",
                                    color = Color(0xFF856404),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth(),
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "الرجاء تسجيل حساب بصفة 'ولي' أولاً، ومن ثم توليد حساب فرعي آمن ومؤمن بالكامل لابنك مع تفعيل سيادة خصوصيته.",
                                    color = Color(0xFF977004),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth(),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                    "super_admin" -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Text(
                                text = "حساب المدير العام للمنصة SaaS هو حساب تشغيلي معرّف مسبقاً لأسباب أمنية وجمركية. لا يتوفر خيار التسجيل المباشر لرتبة المدير العام.",
                                color = Color(0xFF334155),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                lineHeight = 16.sp
                            )
                        }
                    }
                    else -> {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("الاسم الكامل", fontSize = 12.sp) },
                            textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("signup_name_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = roleColor,
                                focusedLabelColor = roleColor
                            )
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("البريد الإلكتروني", fontSize = 12.sp) },
                            textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("signup_email_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = roleColor,
                                focusedLabelColor = roleColor
                            )
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("كلمة المرور", fontSize = 12.sp) },
                            textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("signup_password_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = roleColor,
                                focusedLabelColor = roleColor
                            )
                        )

                        if (selectedRole == "teacher") {
                            OutlinedTextField(
                                value = teacherSchoolCode,
                                onValueChange = { teacherSchoolCode = it },
                                label = { Text("رمز المؤسسة التعليمية (مقدم من المدير)", fontSize = 12.sp) },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .testTag("signup_school_code_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = roleColor,
                                    focusedLabelColor = roleColor
                                )
                            )

                            OutlinedTextField(
                                value = teacherClasses,
                                onValueChange = { teacherClasses = it },
                                label = { Text("الصفوف التي تدرسها مفصولة بفاصلة", fontSize = 12.sp) },
                                placeholder = { Text("مثال: 4AP-1, 4AP-2", fontSize = 12.sp) },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .testTag("signup_classes_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = roleColor,
                                    focusedLabelColor = roleColor
                                )
                            )
                        }

                        if (selectedRole == "admin") {
                            OutlinedTextField(
                                value = schoolNameField,
                                onValueChange = { schoolNameField = it },
                                label = { Text("اسم المؤسسة التعليمية / المدرسة", fontSize = 12.sp) },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .testTag("signup_institution_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = roleColor,
                                    focusedLabelColor = roleColor
                                )
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني", fontSize = 12.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = "Email Icon",
                            tint = Color(0xFF94A3B8)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("login_email_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = roleColor,
                        focusedLabelColor = roleColor
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة المرور", fontSize = 12.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Password Icon",
                            tint = Color(0xFF94A3B8)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("login_password_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = roleColor,
                        focusedLabelColor = roleColor
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    TextButton(
                        onClick = { showForgotPasswordDialog = true },
                        modifier = Modifier.testTag("forgot_password_button")
                    ) {
                        Text(
                            text = "نسيت كلمة المرور؟",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val hideActionButton = isSignUpMode && (selectedRole == "student" || selectedRole == "super_admin")

            if (!hideActionButton) {
                Button(
                    onClick = {
                        if (isSignUpMode) {
                            when (selectedRole) {
                                "parent" -> {
                                    viewModel.signUpParent(email, password, fullName) { success, msg ->
                                        if (success) {
                                            isSignUpMode = false
                                        }
                                    }
                                }
                                "teacher" -> {
                                    viewModel.signUpTeacherWithSchoolCode(
                                        email,
                                        password,
                                        fullName,
                                        teacherSchoolCode,
                                        teacherClasses
                                    ) { success, msg ->
                                        if (success) {
                                            isSignUpMode = false
                                        }
                                    }
                                }
                                "admin" -> {
                                    viewModel.signUpSchoolAdmin(email, password, fullName, schoolNameField) { success, msg ->
                                        if (success) {
                                            isSignUpMode = false
                                        }
                                    }
                                }
                                else -> {
                                    viewModel.signUp(email, password, selectedRole, fullName) { }
                                }
                            }
                        } else {
                            viewModel.signIn(email, password) { }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auth_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = roleColor),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isCloudSyncing
                ) {
                    if (isCloudSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text(
                            text = if (isSignUpMode) "إنشاء حساب جديد" else "تسجيل الدخول",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val canRegisterRole = selectedRole != "super_admin"

            if (canRegisterRole) {
                TextButton(
                    onClick = { isSignUpMode = !isSignUpMode },
                    modifier = Modifier.testTag("auth_toggle_mode_button")
                ) {
                    Text(
                        text = if (isSignUpMode) "لديك حساب بالفعل؟ سجل دخولك" else "ليس لديك حساب؟ إنشاء حساب جديد",
                        fontSize = 12.sp,
                        color = roleColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))

            Text(
                text = "الدخول التجريبي ⚡",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF64748B),
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(bottom = 8.dp)
            )

            DemoLoginRow(
                selectedRole = selectedRole,
                roleColor = roleColor,
                onDemoLoginClick = {
                    email = initialEmail
                    password = initialPassword
                    isSignUpMode = false
                    viewModel.signIn(email, password) { }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "معايير السلامة البيداغوجية والخصوصية (ميثاق COPPA/GDPR) سارية لحماية بيانات طفلك بالكامل.",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Shield Privacy",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            
            BrandFooter(onPrivacyClick = onPrivacyClick)
        }
    }
}
