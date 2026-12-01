# Privacy Policy for SortIt

**Effective Date:** May 1, 2026

## Introduction
Welcome to **SortIt** ("we", "our", or "us"). SortIt is an Android application designed to help users identify and segregate waste items into the correct bins according to Indian Solid Waste Management rules using Artificial Intelligence (AI).

We are committed to protecting your privacy. This policy explains how we handle your data, particularly regarding the use of your device's camera and photos.

## 1. Information We Collect and How We Use It

### a) Camera and Photos (Image Data)
* **Purpose**: SortIt requires access to your device's camera or photo gallery solely for the purpose of analyzing the image to identify the waste item.
* **Processing**: 
    * **Online Mode (Default)**: If an internet connection is available, the app securely transmits the image to the Google Gemini API (Firebase Vertex AI) for classification. The image is processed ephemerally to return a result and is **not** stored, retained, or used to train public models by Google, as per Google Cloud's enterprise privacy commitments.
    * **Offline Mode**: If you enable "Force Offline AI Only" in the settings, or if you have no internet connection, the image is processed entirely on your device using Google ML Kit. In this mode, the image never leaves your device.
* **Storage**: Images captured by the app are saved locally in the app's private, encrypted storage (sandbox) to provide you with a "Scan History." These images are never uploaded to our servers or shared with third parties. You can delete your history at any time within the app.

### b) Usage Analytics (Optional)
* **Purpose**: If you enable "Anonymous Usage Analytics" in the settings, we collect basic, non-personally identifiable telemetry data (such as app crashes, classification success rates, and popular UI screens clicked) via Google Analytics for Firebase.
* **Usage**: This helps us identify bugs and improve the AI mapping accuracy for Indian campus environments.

## 2. What We Do NOT Collect
* **No Personal Data**: We do not collect your name, email address, phone number, or exact GPS location.
* **No Account Required**: The app functions fully without requiring you to create a user account.
* **No Cloud Database**: Your eco-points, streaks, and scan history are saved locally on your device using Android Room and DataStore. If you uninstall the app, this data is deleted permanently.

## 3. Third-Party Services
SortIt utilizes the following third-party services, which have their own privacy policies:
* **Google Play Services**: For core Android functionalities.
* **Firebase Vertex AI (Gemini)**: For online image classification.
* **Google ML Kit**: For offline image classification.
* **Google Analytics for Firebase**: For crash reporting and anonymous analytics (if enabled).

## 4. Children’s Privacy
Our Service does not address anyone under the age of 13. We do not knowingly collect personally identifiable information from children under 13.

## 5. Changes to This Privacy Policy
We may update our Privacy Policy from time to time. We will notify you of any changes by posting the new Privacy Policy on this page and updating the "Effective Date" at the top.

## 6. Contact Us
If you have any questions or suggestions about our Privacy Policy, do not hesitate to contact us at `sortit-support@example.com`.
