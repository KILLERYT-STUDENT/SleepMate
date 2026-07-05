# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK tools.

# Keep the DeviceAdminReceiver
-keep class com.sleepmate.app.receiver.SleepMateAdminReceiver { *; }
