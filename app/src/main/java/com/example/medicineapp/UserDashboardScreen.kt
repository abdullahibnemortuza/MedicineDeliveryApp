package com.example.medicineapp

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun UserDashboardScreen(navController: NavController) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid

    var userName by remember { mutableStateOf("") }
    var medicineName by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }

    // Fetch user's name from users collection
    LaunchedEffect(uid) {
        if (uid != null) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    userName = doc.getString("name") ?: ""
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Failed to fetch name: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Real-time list of user's requests
    val requests = remember { mutableStateListOf<Map<String, Any>>() }
    LaunchedEffect(uid) {
        if (uid != null) {
            db.collection("medicine_requests")
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snapshot, _ ->
                    requests.clear()
                    snapshot?.documents?.forEach { doc ->
                        requests.add(doc.data ?: emptyMap())
                    }
                }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Request Medicine", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = medicineName,
            onValueChange = { medicineName = it },
            label = { Text("Medicine Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = deliveryAddress,
            onValueChange = { deliveryAddress = it },
            label = { Text("Delivery Address") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = contactNumber,
            onValueChange = { contactNumber = it },
            label = { Text("Contact Number") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (medicineName.isNotBlank() && deliveryAddress.isNotBlank() && contactNumber.isNotBlank() && uid != null) {
                    val request = mapOf(
                        "medicineName" to medicineName,
                        "deliveryAddress" to deliveryAddress,
                        "contactNumber" to contactNumber,
                        "userId" to uid,
                        "name" to userName,
                        "status" to "pending"
                    )
                    db.collection("medicine_requests").add(request)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Request sent", Toast.LENGTH_SHORT).show()
                            medicineName = ""
                            deliveryAddress = ""
                            contactNumber = ""
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Request") }

        Spacer(Modifier.height(16.dp))
        Text("Your Requests:", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(requests.size) { index ->
                val req = requests[index]
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Medicine: ${req["medicineName"] ?: ""}")
                        Text("Address: ${req["deliveryAddress"] ?: ""}")
                        Text("Contact: ${req["contactNumber"] ?: ""}")
                        Text("Status: ${req["status"] ?: ""}")
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                auth.signOut()
                navController.navigate("login") { popUpTo("login") { inclusive = true } }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.customBtnColor))
        ) {
            Text("Logout")
        }
    }
}
