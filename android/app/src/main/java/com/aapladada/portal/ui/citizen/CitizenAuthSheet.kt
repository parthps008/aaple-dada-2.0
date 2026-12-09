package com.aapladada.portal.ui.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkPrimary
import com.aapladada.portal.ui.theme.RedSoft
import com.aapladada.portal.ui.theme.RedUrgent
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.viewmodel.PortalViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenAuthSheet(
    viewModel: PortalViewModel,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val wards by viewModel.wards.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()
    val activeWards = remember(wards) { wards.filter { it.isActive } }
    val scope = rememberCoroutineScope()

    var isRegisterMode by remember { mutableStateOf(false) }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedWard by remember(activeWards) {
        mutableStateOf(activeWards.firstOrNull()?.name ?: "")
    }
    var wardMenuExpanded by remember { mutableStateOf(false) }

    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Segmented Switch ONLY for Citizens (No Admin option here!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!isRegisterMode) Color.White else Color.Transparent)
                        .clickable { isRegisterMode = false; errorMsg = "" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.tr("नागरिक लॉगिन", "Citizen Login", isEnglish),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (!isRegisterMode) SaffronPrimary else InkMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isRegisterMode) Color.White else Color.Transparent)
                        .clickable { isRegisterMode = true; errorMsg = "" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.tr("नवीन नागरिक नोंदणी", "New Registration", isEnglish),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isRegisterMode) SaffronPrimary else InkMuted
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SaffronSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRegisterMode) Icons.Rounded.PersonAdd else Icons.Rounded.Person,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isRegisterMode) {
                    AppStrings.tr("नवीन नागरिक खाते नोंदणी", "Register Citizen Account", isEnglish)
                } else {
                    AppStrings.tr("नागरिक खाते प्रवेश", "Citizen Account Sign In", isEnglish)
                },
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
            Text(
                text = AppStrings.tr("तुमच्या तक्रारी आणि निवारण स्थिती पाहण्यासाठी प्रवेश करा", "Sign in to track your submitted grievances & status", isEnglish),
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )

            if (errorMsg.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RedSoft)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = RedUrgent)
                    Text(text = errorMsg, color = RedUrgent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(Modifier.height(14.dp))

            if (!isRegisterMode) {
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text(AppStrings.tr("नोंदणीकृत मोबाईल क्र. किंवा नाव", "Registered Mobile No. or Name", isEnglish)) },
                    placeholder = { Text(AppStrings.tr("नोंदणीकृत १० अंकी मोबाईल क्र. किंवा नाव", "Enter 10-digit mobile no. or name", isEnglish)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(AppStrings.tr("पासवर्ड", "Password", isEnglish)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = {
                        errorMsg = ""
                        loading = true
                        scope.launch {
                            val res = viewModel.loginCitizen(identifier, password)
                            loading = false
                            res.onSuccess { onDismiss() }
                                .onFailure { errorMsg = it.localizedMessage ?: AppStrings.tr("लॉगिन अयशस्वी झाले", "Login failed", isEnglish) }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    if (loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(AppStrings.tr("प्रवेश करा (Login)", "Sign In", isEnglish), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            } else {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(AppStrings.tr("पूर्ण नाव *", "Full Name *", isEnglish)) },
                    placeholder = { Text(AppStrings.tr("आपले संपूर्ण नाव लिहा", "Enter your full name", isEnglish)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { input -> mobile = input.filter { it.isDigit() }.take(10) },
                    label = { Text(AppStrings.tr("मोबाईल क्रमांक (१० अंकी) *", "Mobile Number (10 digits) *", isEnglish)) },
                    placeholder = { Text(AppStrings.tr("१० अंकी मोबाईल क्रमांक", "10-digit mobile number", isEnglish)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(10.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if (selectedWard.isBlank()) AppStrings.tr("प्रभाग निवडा...", "Select Ward / Village...", isEnglish) else AppStrings.wardLabel(selectedWard, isEnglish),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(AppStrings.tr("गाव / प्रभाग / परिसर *", "Village / Ward / Area *", isEnglish)) },
                        trailingIcon = {
                            IconButton(onClick = { wardMenuExpanded = true }) {
                                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { wardMenuExpanded = true },
                        shape = RoundedCornerShape(14.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { wardMenuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = wardMenuExpanded,
                        onDismissRequest = { wardMenuExpanded = false }
                    ) {
                        activeWards.forEach { w ->
                            DropdownMenuItem(
                                text = { Text(AppStrings.wardLabel(w.name, isEnglish), fontSize = 13.5.sp) },
                                onClick = {
                                    selectedWard = w.name
                                    wardMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(AppStrings.tr("ईमेल पत्ता (ऐच्छिक)", "Email Address (Optional)", isEnglish)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(AppStrings.tr("गुप्त पासवर्ड (किमान ६ अक्षरे) *", "Password (min 6 chars) *", isEnglish)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = {
                        errorMsg = ""
                        loading = true
                        scope.launch {
                            val res = viewModel.registerCitizen(
                                fullName = fullName,
                                mobile = mobile,
                                wardVillage = selectedWard.ifBlank { "विटा-खानापूर" },
                                password = password,
                                email = email
                            )
                            loading = false
                            res.onSuccess { onDismiss() }
                                .onFailure { errorMsg = it.localizedMessage ?: AppStrings.tr("नोंदणी अयशस्वी झाली", "Registration failed", isEnglish) }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    if (loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(AppStrings.tr("नोंदणी पूर्ण करा (Register)", "Complete Registration", isEnglish), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
