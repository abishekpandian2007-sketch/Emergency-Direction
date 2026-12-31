const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * Admin Emergency Alert Push Notification Handler.
 * Verifies that the authenticated caller has the "admin" role in Firestore `/users/{uid}`
 * before broadcasting FCM push alerts to the school topic.
 */
exports.sendAdminEmergencyAlert = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "Authentication required to send emergency alerts.");
  }

  const callerUid = context.auth.uid;
  const { schoolId, title, message, disasterType, severity } = data;

  if (!schoolId || !title || !message || !disasterType) {
    throw new functions.https.HttpsError("invalid-argument", "Missing required alert payload parameters.");
  }

  const userDoc = await admin.firestore().collection("users").doc(callerUid).get();
  if (!userDoc.exists || userDoc.data().role !== "admin") {
    throw new functions.https.HttpsError("permission-denied", "Access Denied: Only School Administrators can issue alerts.");
  }

  const alertRef = admin.firestore().collection("schools").doc(schoolId).collection("alerts").doc();
  const alertPayload = {
    alertId: alertRef.id,
    title: title,
    description: message,
    disasterType: disasterType,
    severity: severity || "RED",
    issuedByUid: callerUid,
    timestamp: admin.firestore.FieldValue.serverTimestamp(),
    isActive: true
  };

  await alertRef.set(alertPayload);

  const topicName = `school_${schoolId}`;
  const fcmMessage = {
    notification: {
      title: `🚨 EMERGENCY ALERT: ${title}`,
      body: message
    },
    data: {
      alertId: alertRef.id,
      route_target: "alert_detail",
      disasterType: disasterType,
      severity: severity || "RED",
      schoolId: schoolId
    },
    topic: topicName
  };

  try {
    const response = await admin.messaging().send(fcmMessage);
    return { success: true, alertId: alertRef.id, messageId: response };
  } catch (error) {
    console.error("FCM Push Dispatch Error:", error);
    throw new functions.https.HttpsError("internal", `Failed to dispatch FCM push: ${error.message}`);
  }
});

/**
 * Admin User Provisioning Function.
 * Creates/Updates user profile and assigns roles strictly on the server side.
 */
exports.adminCreateOrUpdateUser = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "Authentication required.");
  }

  const callerUid = context.auth.uid;
  const { schoolId, email, name, role, classId } = data;

  const callerDoc = await admin.firestore().collection("users").doc(callerUid).get();
  if (!callerDoc.exists || callerDoc.data().role !== "admin") {
    throw new functions.https.HttpsError("permission-denied", "Only School Administrators can create user accounts.");
  }

  let userRecord;
  try {
    userRecord = await admin.auth().getUserByEmail(email);
  } catch (e) {
    userRecord = await admin.auth().createUser({ email: email, displayName: name });
    const link = await admin.auth().generatePasswordResetLink(email);
    console.log(`Password setup link generated for ${email}: ${link}`);
  }

  const userDocRef = admin.firestore().collection("users").doc(userRecord.uid);
  await userDocRef.set({
    uid: userRecord.uid,
    email: email,
    name: name,
    role: role,
    schoolId: schoolId,
    classId: classId || null,
    isDisabled: false,
    createdAt: admin.firestore.FieldValue.serverTimestamp()
  }, { merge: true });

  // Record Security Audit Log
  await admin.firestore().collection("schools").doc(schoolId).collection("auditLogs").add({
    action: "USER_PROVISIONED",
    performedByAdminUid: callerUid,
    targetUid: userRecord.uid,
    targetEmail: email,
    targetRole: role,
    timestamp: admin.firestore.FieldValue.serverTimestamp()
  });

  return { success: true, uid: userRecord.uid, email: email };
});

/**
 * Admin Disable User Function with Security Safeguards.
 * Prevents admins from disabling themselves or removing the last admin in school.
 */
exports.adminDisableUser = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "Authentication required.");
  }

  const callerUid = context.auth.uid;
  const { schoolId, targetUid } = data;

  if (targetUid === callerUid) {
    throw new functions.https.HttpsError("invalid-argument", "Security Safeguard: Admins cannot disable their own account.");
  }

  const callerDoc = await admin.firestore().collection("users").doc(callerUid).get();
  if (!callerDoc.exists || callerDoc.data().role !== "admin") {
    throw new functions.https.HttpsError("permission-denied", "Only School Administrators can disable user accounts.");
  }

  const targetDoc = await admin.firestore().collection("users").doc(targetUid).get();
  if (!targetDoc.exists) {
    throw new functions.https.HttpsError("not-found", "Target user profile not found.");
  }

  if (targetDoc.data().role === "admin") {
    const adminSnapshot = await admin.firestore().collection("users")
      .where("schoolId", "==", schoolId)
      .where("role", "==", "admin")
      .where("isDisabled", "==", false)
      .get();

    if (adminSnapshot.size <= 1) {
      throw new functions.https.HttpsError("failed-precondition", "Security Safeguard: Cannot disable the last remaining admin for this school.");
    }
  }

  await admin.auth().updateUser(targetUid, { disabled: true });
  await admin.firestore().collection("users").doc(targetUid).update({ isDisabled: true });

  // Record Audit Log
  await admin.firestore().collection("schools").doc(schoolId).collection("auditLogs").add({
    action: "USER_DISABLED",
    performedByAdminUid: callerUid,
    targetUid: targetUid,
    timestamp: admin.firestore.FieldValue.serverTimestamp()
  });

  return { success: true, message: `Account ${targetUid} disabled and access revoked.` };
});
