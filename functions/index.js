const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * Admin Emergency Alert Push Notification Handler.
 * Verifies that the authenticated caller has the "admin" role in Firestore `/users/{uid}`
 * before broadcasting FCM push alerts to the school topic.
 */
exports.sendAdminEmergencyAlert = functions.https.onCall(async (data, context) => {
  // 1. Verify Authentication
  if (!context.auth) {
    throw new functions.https.HttpsError(
      "unauthenticated",
      "Authentication required to send emergency alerts."
    );
  }

  const callerUid = context.auth.uid;
  const { schoolId, title, message, disasterType, severity } = data;

  if (!schoolId || !title || !message || !disasterType) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Missing required alert payload parameters (schoolId, title, message, disasterType)."
    );
  }

  // 2. Fetch Caller User Profile from Firestore to Enforce Admin Role
  const userDoc = await admin.firestore().collection("users").doc(callerUid).get();

  if (!userDoc.exists) {
    throw new functions.https.HttpsError(
      "notFound",
      "User profile record not found in Firestore."
    );
  }

  const userData = userDoc.data();

  if (userData.role !== "admin") {
    throw new functions.https.HttpsError(
      "permission-denied",
      "Access Denied: Only School Administrators can issue emergency push alerts."
    );
  }

  // 3. Save Disaster Alert to Firestore Database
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

  // 4. Construct & Dispatch FCM Push Notification Message to School Topic
  const topicName = `school_${schoolId}`;
  const fcmMessage = {
    notification: {
      title: `🚨 EMERGENCY ALERT: ${title}`,
      body: message
    },
    data: {
      alertId: alertRef.id,
      disasterType: disasterType,
      severity: severity || "RED",
      schoolId: schoolId
    },
    topic: topicName
  };

  try {
    const response = await admin.messaging().send(fcmMessage);
    return {
      success: true,
      alertId: alertRef.id,
      messageId: response,
      message: `Emergency alert successfully broadcast to topic '${topicName}'.`
    };
  } catch (error) {
    console.error("FCM Push Dispatch Error:", error);
    throw new functions.https.HttpsError(
      "internal",
      `Failed to dispatch FCM push notification: ${error.message}`
    );
  }
});
