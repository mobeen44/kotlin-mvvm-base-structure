package com.android.framework.mvvm.utils

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.text.ClipboardManager
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.android.framework.mvvm.R
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.lang.Exception
import java.net.URI
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/**
 * Created by Saad on 11/26/2021.
 */
object AppUtil {
    val APP_DATE_FORMAT = "dd-MMM-yyyy"
    val APP_DATE_FORMAT_2 = "dd-MMM-yyyy hh:mm aa"
    private val TAG = "AppUtils"
    val DATE_FORMAT_1 = "yyyy-MM-dd HH:mm:ss"
    val DATE_FORMAT_2 = "dd-MM-yyyy"
    val DATE_FORMAT_3 = "dd-MMM-yyyy"
    val DATE_FORMAT_4 = "dd-MMM-yy HH:mm:ss"

    const val DATE_FORMAT_SERVER = "yyyy-MM-dd"
    const val VIEW_DATE_FORMAT = "dd/MM/yyyy"
    const val RECEIVED_DATE_FORMAT = "yyyy-MM-dd hh:mm:ss"
    const val VIEW_DATE_FORMAT2 = "MM/yyyy"

    const val TIME_FORMAT_SERVER = "yyyy-MM-dd HH:mm:ss"
    const val TIME_FORMAT = "dd-MMM-yyyy"

    val SECOND: Long = 1000
    val MINT: Long = 60 * SECOND
    val HOUR: Long = 60 * MINT
    val DAY: Long = 24 * HOUR
    val WEEK: Long = 7 * DAY
    val MONTH: Long = 30 * DAY

//    public static void hideKeyboard(Context conte
//        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
//        imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
//    }

    //    public static void hideKeyboard(Context conte
    //        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
    //        imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
    //    }
    fun showKeyboard(context: Context) {
        val imm = context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, 0)
    }

    fun formatDecimals(value: Long): String? {
        val formatter = DecimalFormat("#,###,###")
        return formatter.format(value)
    }

    fun hideKeyboard(activity: Activity) {
        val imm = activity.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        //Find the currently focused view, so we can grab the correct window token from it.
        var view = activity.currentFocus
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = View(activity)
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0)
    }

    fun hideKeyboard(activity: Activity, view: View?) {
        var view = view
        val imm = activity.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        //Find the currently focused view, so we can grab the correct window token from it.
//        View view = activity.getCurrentFocus();
//        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = View(activity)
        }
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun getFormattedDate(dateFormat: String?, oldDate: String?): String? {
        var dateTime: Date? = null
        val sdfParser = SimpleDateFormat(dateFormat)
        val sdfFormatter = SimpleDateFormat(DATE_FORMAT_3)
        try {
            dateTime = sdfParser.parse(oldDate)
            return if (dateTime != null) {
                sdfFormatter.format(dateTime)
            } else {
                oldDate
            }
        } catch (parseException: ParseException) {
            parseException.printStackTrace()
            return oldDate
        }
    }

    fun isHearingAboveToday(date: String?): Boolean {
        var dateTime: Date? = null
        val sdfParser = SimpleDateFormat(DATE_FORMAT_SERVER)
        try {
            dateTime = sdfParser.parse(date)
            return if (dateTime != null) {
                dateTime.after(Date())
            } else {
                false
            }
        } catch (parseException: ParseException) {
            parseException.printStackTrace()
            return false
        }
    }

    fun isHearingToday(date: String?): Boolean {
        var dateTime: Date? = null
        var currentDate = Date()
        val sdfParser = SimpleDateFormat(DATE_FORMAT_SERVER)
        try {
            val strCurrentDate = sdfParser.format(currentDate)
            currentDate = sdfParser.parse(strCurrentDate)
            dateTime = sdfParser.parse(date)
            return if (dateTime != null) {
                (dateTime == currentDate)
            } else {
                false
            }
        } catch (parseException: ParseException) {
            parseException.printStackTrace()
            return false
        }
    }

    fun getFormattedDate(oldDateFormat: String?, newOldFormat: String?, oldDate: String?): String? {
        var dateTime: Date? = null
        val sdfParser = SimpleDateFormat(newOldFormat)
        val sdfFormatter = SimpleDateFormat(oldDateFormat)
        try {
            dateTime = sdfParser.parse(oldDate)
            return if (dateTime != null) {
                sdfFormatter.format(dateTime)
            } else {
                oldDate
            }
        } catch (parseException: ParseException) {
            parseException.printStackTrace()
            return oldDate
        }
    }

    fun isValidPhoneNumber(number: String): Boolean {
        if (number.length == 12) {
            if (number.startsWith("03")) {
                return true
            }
        }
        if (number.length == 11 && !number.contains("-")) {
            if (number.startsWith("03")) {
                return true
            }
        }
        return false
    }

    fun isValidCNIC(cnicNumber: String): Boolean {
        if (cnicNumber.trim { it <= ' ' }.replace("-".toRegex(), "").length == 13) {
            if (cnicNumber.replace("0".toRegex(), "").length > 0) {
                return true
            }
        }
        return false
    }

    fun isValidPassword(number: String): Boolean {
        return number.length >= 8
    }

    fun isValidPasswordWithOutNumber(number: String): Boolean {
        return number.length > 0
    }

    fun isEmailValid(email: String): Boolean {
        var isValid = false
        try {
            val expression =
                "^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}$"
            val inputStr: CharSequence = email
            val pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE)
            val matcher = pattern.matcher(inputStr)
            if (matcher.matches()) {
                isValid = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return isValid
    }

    /*public static boolean isVehicleNumberValid(String numberPlate) {
        boolean isValid = false;
        try {
            String expression = "^[A-Z]{1,3} [0-9]{1,4}$";
            CharSequence inputStr = numberPlate;
            Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(inputStr);
            if (matcher.matches()) {
                isValid = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return isValid;
    }*/

    /*public static boolean isVehicleNumberValid(String numberPlate) {
        boolean isValid = false;
        try {
            String expression = "^[A-Z]{1,3} [0-9]{1,4}$";
            CharSequence inputStr = numberPlate;
            Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(inputStr);
            if (matcher.matches()) {
                isValid = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return isValid;
    }*/
    fun isVehicleNumberValid(vehicleNumber: String): Boolean {
        var isValid = false
        try {
            val expression =
                "^[A-Z]{2,3} [0-9]{1,4}||[A-Z]{2,3}-[0-9]{2}-[0-9]{1,4}|[A-Z]{2,3}-[0-9]{2}[a-zA-Z]{1}-[0-9]{1,4}$"
            val inputStr: CharSequence = vehicleNumber
            val pattern = Pattern.compile(expression)
            val matcher = pattern.matcher(inputStr)
            if (matcher.matches()) {
                isValid = true
            }
        } catch (e: Exception) {
            Log.w(TAG, "isVehcileNumValid Message = $e")
        }
        return isValid
    }

    fun isAssesseeCodeValid(assesseeCode: String): Boolean {
        var isValid = false
        try {
            val expression = "^[A-Z]{3}-[a-zA-Z]{1}[0-9]{2}-[0-9]{1,5}$"
            val inputStr: CharSequence = assesseeCode
            val pattern = Pattern.compile(expression)
            val matcher = pattern.matcher(inputStr)
            if (matcher.matches()) {
                isValid = true
            }
        } catch (e: Exception) {
            Log.w(TAG, "isAssesseeValid Message = $e")
        }
        return isValid
    }

//    public static int getDayDifference(String date) {
//        int dayDifference = 0;
//        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.VIEW_DATE_FORMAT, Locale.US);
//        dayDifference = (int) getDateDiff(new SimpleDateFormat(AppConstants.VIEW_DATE_FORMAT), date, sdf.format(new Date()));
//        return dayDifference;
//    }

    //    public static int getDayDifference(String date) {
    //        int dayDifference = 0;
    //        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.VIEW_DATE_FORMAT, Locale.US);
    //        dayDifference = (int) getDateDiff(new SimpleDateFormat(AppConstants.VIEW_DATE_FORMAT), date, sdf.format(new Date()));
    //        return dayDifference;
    //    }
    fun getDayDifference(date: String): Int {
        var numberOfDays = 0
        try {
            var sdf = SimpleDateFormat(RECEIVED_DATE_FORMAT)
            if (date.split(" ").toTypedArray().size > 1) {
                sdf = SimpleDateFormat(DATE_FORMAT_SERVER)
            }
            val date1 = sdf.parse(date)
            val date2 = sdf.parse(
                SimpleDateFormat(DATE_FORMAT_SERVER, Locale.getDefault()).format(
                    Date()
                )
            )
            val cal1 = Calendar.getInstance()
            val cal2 = Calendar.getInstance()
            cal1.time = date1
            cal1[Calendar.HOUR_OF_DAY] = 0
            cal2.time = date2
            cal2[Calendar.HOUR_OF_DAY] = 0
            while (cal1.before(cal2)) {
                if (Calendar.SUNDAY != cal1[Calendar.DAY_OF_WEEK]) {
                    numberOfDays++
                }
                cal1.add(Calendar.DATE, 1)
            }
            println(numberOfDays)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return numberOfDays
    }

    fun showSnackBar(message: String?, view: View?) {
        if (view != null) {
            Snackbar.make(view, message!!, Snackbar.LENGTH_SHORT).show()
        }
    }

    fun getDateDiff(format: SimpleDateFormat, oldDate: String?, newDate: String?): Long {
        try {
            return TimeUnit.DAYS.convert(
                format.parse(newDate).time - format.parse(oldDate).time,
                TimeUnit.MILLISECONDS
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return 0
        }
    }

    fun isBrokenSamsungDevice(): Boolean {
        return (Build.MANUFACTURER.equals("samsung", ignoreCase = true)
                && isBetweenAndroidVersions(
            Build.VERSION_CODES.LOLLIPOP,
            Build.VERSION_CODES.LOLLIPOP_MR1
        ))
    }

    fun isBetweenAndroidVersions(min: Int, max: Int): Boolean {
        return Build.VERSION.SDK_INT >= min && Build.VERSION.SDK_INT <= max
    }

    fun getFileExtension(uri: String): String? {
        var extension: String? = null
        if (uri.contains(".")) {
            extension = uri.substring(uri.lastIndexOf("."))
        }
        return extension
    }

    fun decodeAdjustedFileHD(fileName: String?): Bitmap? {
        if (fileName != null) {
            val imageFile = File(fileName)
            return adjustOrientation(
                decodeFile(imageFile, 400),
                imageFile.toURI()
            )
        }
        return null
    }

    fun adjustOrientation(bmp: Bitmap?, uri: URI): Bitmap? {
        try {
            val exif = ExifInterface(uri.path)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val matrix = Matrix()
            if (orientation == 6) {
                matrix.postRotate(90f)
            }
            return Bitmap.createBitmap(
                bmp!!, 0, 0, bmp.width,
                bmp.height, matrix, true
            )
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    fun decodeFile(f: File?, simpleSize: Int): Bitmap? {
        try {
            // decode image size
            val o = BitmapFactory.Options()
            o.inJustDecodeBounds = true
            BitmapFactory.decodeStream(FileInputStream(f), null, o)

            // Find the correct scale value. It should be the power of 2.
            val REQUIRED_SIZE = simpleSize
            var width_tmp = o.outWidth
            var height_tmp = o.outHeight
            var scale = 1
            while (true) {
                if (width_tmp / 2 < REQUIRED_SIZE
                    || height_tmp / 2 < REQUIRED_SIZE
                ) {
                    break
                }
                width_tmp /= 2
                height_tmp /= 2
                scale *= 2
            }

            // decode with inSampleSize
            val o2 = BitmapFactory.Options()
            o2.inSampleSize = scale
            return BitmapFactory.decodeStream(FileInputStream(f), null, o2)
        } catch (exception: FileNotFoundException) {
            DebugHelperUtility.trackException(TAG, exception)
        } catch (error: OutOfMemoryError) {
            DebugHelperUtility.trackError(error)
        }
        return null
    }

    //PKM
    val FORMAT_DATE_SERVER = "dd/MM/yyyy"
    val FORMATTED_DATE = "dd MMM, yyyy"
    val FORMAT_TIME_APPOINTMENT = "kk:mm:ss"
    val REMOVE_TIME_APPOINTMENT = "16:00:00"

    fun checkTimeForAppointment(): Boolean {
        val sdf = SimpleDateFormat(
            FORMAT_TIME_APPOINTMENT,
            Locale.ENGLISH
        )
        try {
            val strDate = sdf.parse(REMOVE_TIME_APPOINTMENT)
            val todayDate = sdf.parse(sdf.format(Date(System.currentTimeMillis())))
            if (todayDate.after(strDate)) {
                return true
            }
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return false
    }

//    public static void showDatePickerMonth(Context context, final DatePickerInterface datePickerInterface) {
//        try {
//            Calendar calenderObj = GregorianCalendar.getInstance();
//            int mYear = calenderObj.get(GregorianCalendar.YEAR);
//            int mMonth = calenderObj.get(GregorianCalendar.MONTH);
//            int mDay = calenderObj.get(GregorianCalendar.DAY_OF_MONTH);
//
////            int lastDay = calenderObj.getActualMaximum(Calendar.DAY_OF_MONTH);
//            int lastDay = mDay + 7;
//            String startDate;
//            if (checkTimeForAppointment()) {
//                startDate = (mDay + 2) + "/" + (mMonth + 1) + "/" + mYear;
//            } else {
//                startDate = (mDay + 1) + "/" + (mMonth + 1) + "/" + mYear;
//            }
//
//            String endDate = lastDay + "/" + (mMonth + 1) + "/" + mYear;
//
//            SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DATE_SERVER);
//            Date dateStart = sdf.parse(startDate);
//            Date dateEnd = sdf.parse(endDate);
//            long dateMillisStart = dateStart.getTime();
//            long dateMillisEnd = dateEnd.getTime();
//
//            // Launch Date Picker Dialog
//            DatePickerDialog dpd = new DatePickerDialog(context,
//                    new DatePickerDialog.OnDateSetListener() {
//
//                        @Override
//                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
//                            Calendar calenderObj = GregorianCalendar.getInstance();
//                            calenderObj.set(year, monthOfYear, dayOfMonth);
//
//                            String dob = pad(dayOfMonth) + "/" + pad((monthOfYear + 1)) + "/" + pad(year);
//
//                            if (calenderObj.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
//                                datePickerInterface.onDatePicked(dob, changeFormat(FORMAT_DATE_SERVER, "MMM dd, yyyy", dob), false);
//                            } else {
//                                datePickerInterface.onDatePicked(dob, changeFormat(FORMAT_DATE_SERVER, "MMM dd, yyyy", dob), true);
//                            }
//                        }
//
//                        private String pad(int c) {
//                            if (c >= 10)
//                                return String.valueOf(c);
//                            else
//                                return "0" + String.valueOf(c);
//                        }
//                    }, mYear, mMonth, mDay);
//
//            dpd.getDatePicker().setMaxDate(dateMillisEnd);
//            dpd.getDatePicker().setMinDate(dateMillisStart);
//            dpd.show();
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//    }

    //    public static void showDatePickerMonth(Context context, final DatePickerInterface datePickerInterface) {
    //        try {
    //            Calendar calenderObj = GregorianCalendar.getInstance();
    //            int mYear = calenderObj.get(GregorianCalendar.YEAR);
    //            int mMonth = calenderObj.get(GregorianCalendar.MONTH);
    //            int mDay = calenderObj.get(GregorianCalendar.DAY_OF_MONTH);
    //
    ////            int lastDay = calenderObj.getActualMaximum(Calendar.DAY_OF_MONTH);
    //            int lastDay = mDay + 7;
    //            String startDate;
    //            if (checkTimeForAppointment()) {
    //                startDate = (mDay + 2) + "/" + (mMonth + 1) + "/" + mYear;
    //            } else {
    //                startDate = (mDay + 1) + "/" + (mMonth + 1) + "/" + mYear;
    //            }
    //
    //            String endDate = lastDay + "/" + (mMonth + 1) + "/" + mYear;
    //
    //            SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DATE_SERVER);
    //            Date dateStart = sdf.parse(startDate);
    //            Date dateEnd = sdf.parse(endDate);
    //            long dateMillisStart = dateStart.getTime();
    //            long dateMillisEnd = dateEnd.getTime();
    //
    //            // Launch Date Picker Dialog
    //            DatePickerDialog dpd = new DatePickerDialog(context,
    //                    new DatePickerDialog.OnDateSetListener() {
    //
    //                        @Override
    //                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
    //                            Calendar calenderObj = GregorianCalendar.getInstance();
    //                            calenderObj.set(year, monthOfYear, dayOfMonth);
    //
    //                            String dob = pad(dayOfMonth) + "/" + pad((monthOfYear + 1)) + "/" + pad(year);
    //
    //                            if (calenderObj.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
    //                                datePickerInterface.onDatePicked(dob, changeFormat(FORMAT_DATE_SERVER, "MMM dd, yyyy", dob), false);
    //                            } else {
    //                                datePickerInterface.onDatePicked(dob, changeFormat(FORMAT_DATE_SERVER, "MMM dd, yyyy", dob), true);
    //                            }
    //                        }
    //
    //                        private String pad(int c) {
    //                            if (c >= 10)
    //                                return String.valueOf(c);
    //                            else
    //                                return "0" + String.valueOf(c);
    //                        }
    //                    }, mYear, mMonth, mDay);
    //
    //            dpd.getDatePicker().setMaxDate(dateMillisEnd);
    //            dpd.getDatePicker().setMinDate(dateMillisStart);
    //            dpd.show();
    //        } catch (ParseException e) {
    //            e.printStackTrace();
    //        }
    //    }
    fun changeFormat(oldFormat: String?, newFormat: String?, date: String?): String? {
        val sdf = SimpleDateFormat(oldFormat)
        try {
            val d = sdf.parse(date)
            sdf.applyPattern(newFormat)
            return sdf.format(d)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return ""
    }

//    public static void showDatePickerSunday(Context context, final DatePickerInterface datePickerInterface) {
//        try {
//            Calendar calenderObj = GregorianCalendar.getInstance();
//            int mYear = calenderObj.get(GregorianCalendar.YEAR);
//            int mMonth = calenderObj.get(GregorianCalendar.MONTH);
//            int mDay = calenderObj.get(GregorianCalendar.DAY_OF_MONTH);
//
//            // Launch Date Picker Dialog
//            DatePickerDialog dpd = new DatePickerDialog(context,
//                    new DatePickerDialog.OnDateSetListener() {
//
//                        @Override
//                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
//
//                            Calendar calenderObj = GregorianCalendar.getInstance();
//                            calenderObj.set(year, monthOfYear, dayOfMonth);
//
//                            String dob = pad(dayOfMonth) + "/" + pad((monthOfYear + 1)) + "/" + pad(year);
//                            datePickerInterface.onDatePicked(dob, changeFormat(FORMAT_DATE_SERVER, "MMM dd, yyyy", dob), true);
//                        }
//
//                        private String pad(int c) {
//                            if (c >= 10)
//                                return String.valueOf(c);
//                            else
//                                return "0" + String.valueOf(c);
//                        }
//                    }, mYear, mMonth, mDay);
//
////            dpd.getDatePicker().setMaxDate(dateMillisEnd);
////            dpd.getDatePicker().setMinDate(dateMillisStart);
//            dpd.show();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

//    public static void showDialogAppointment(Context mContext, PKMMyAppointment myAppointment, boolean finish) {
//        AlertDialog dialog = new AlertDialog.Builder(mContext)
//                .setView(R.layout.dialog_appointment_detail)
//                .setCancelable(false)
//                .build();
//
//        dialog.setButton(AlertDialog.BUTTON_POSITIVE, "Ok",
//                new DialogInterface.OnClickListener() {
//                    public void onClick(DialogInterface dialog, int which) {
//                        if (finish) {
//                            ((Activity) mContext).finish();
//                        }
//                    }
//                });
//
//        TextView mTvName = (TextView) dialog.findViewById(R.id.tv_name);
//        TextView mTvBookingNumber = (TextView) dialog.findViewById(R.id.tv_booking_number);
//        TextView mTvServiceType = (TextView) dialog.findViewById(R.id.tv_service_type);
//        TextView mTvDistrict = (TextView) dialog.findViewById(R.id.tv_district);
//        TextView mTvCnic = (TextView) dialog.findViewById(R.id.tv_cnic);
//        TextView mTvDate = (TextView) dialog.findViewById(R.id.tv_date);
//        TextView mTvStatus = (TextView) dialog.findViewById(R.id.tv_status);
//        ImageView mIvStatus = (ImageView) dialog.findViewById(R.id.iv_status);
//        TextView mTvTime = (TextView) dialog.findViewById(R.id.tv_time);
//
//        List<PKMServiceTypeList> serviceTypeLists = ServiceTypeList.find(ServiceTypeList.class, "app_type=?", myAppointment.getAppType());
//        if (serviceTypeLists != null && serviceTypeLists.size() > 0) {
//            mTvServiceType.setText(serviceTypeLists.get(0).getCompleteName());
//        } else {
//            mTvServiceType.setText(myAppointment.getAppType());
//        }
//
//        mTvTime.setText(myAppointment.getSlotTime());
//        mTvName.setText(myAppointment.getName());
//        mTvBookingNumber.setText(myAppointment.getBookingNumber());
//        mTvDistrict.setText(myAppointment.getDistrictName());
//        mTvCnic.setText(myAppointment.getCnic());
//        mTvDate.setText(myAppointment.getDate());
//
//        if (Utility.getInstance().isNetworkAvailable(mContext)) {
//            mTvStatus.setText(myAppointment.getBookingStatus());
//            switch (myAppointment.getBookingStatus().toLowerCase()) {
//                case AppConstants.STATUS_EXPIRED:
//                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_expired));
//                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.expired));
//                    break;
//                case AppConstants.STATUS_COMPLETED:
//                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_completed));
//                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.completed));
//                    break;
//                case AppConstants.STATUS_IN_PROGRESS:
//                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_inprogress));
//                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.in_progress));
//                    break;
//                case AppConstants.STATUS_UPCOMING:
//                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_upcoming));
//                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.up_coming));
//                    break;
//            }
//        } else {
//            mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_not_available));
//            mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.no_internet));
//            mTvStatus.setText("Not Available");
//        }
//
//        dialog.show();
//    }

    //    public static void showDatePickerSunday(Context context, final DatePickerInterface datePickerInterface) {
    //        try {
    //            Calendar calenderObj = GregorianCalendar.getInstance();
    //            int mYear = calenderObj.get(GregorianCalendar.YEAR);
    //            int mMonth = calenderObj.get(GregorianCalendar.MONTH);
    //            int mDay = calenderObj.get(GregorianCalendar.DAY_OF_MONTH);
    //
    //            // Launch Date Picker Dialog
    //            DatePickerDialog dpd = new DatePickerDialog(context,
    //                    new DatePickerDialog.OnDateSetListener() {
    //
    //                        @Override
    //                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
    //
    //                            Calendar calenderObj = GregorianCalendar.getInstance();
    //                            calenderObj.set(year, monthOfYear, dayOfMonth);
    //
    //                            String dob = pad(dayOfMonth) + "/" + pad((monthOfYear + 1)) + "/" + pad(year);
    //                            datePickerInterface.onDatePicked(dob, changeFormat(FORMAT_DATE_SERVER, "MMM dd, yyyy", dob), true);
    //                        }
    //
    //                        private String pad(int c) {
    //                            if (c >= 10)
    //                                return String.valueOf(c);
    //                            else
    //                                return "0" + String.valueOf(c);
    //                        }
    //                    }, mYear, mMonth, mDay);
    //
    ////            dpd.getDatePicker().setMaxDate(dateMillisEnd);
    ////            dpd.getDatePicker().setMinDate(dateMillisStart);
    //            dpd.show();
    //        } catch (Exception e) {
    //            e.printStackTrace();
    //        }
    //    }
    //    public static void showDialogAppointment(Context mContext, PKMMyAppointment myAppointment, boolean finish) {
    //        AlertDialog dialog = new AlertDialog.Builder(mContext)
    //                .setView(R.layout.dialog_appointment_detail)
    //                .setCancelable(false)
    //                .build();
    //
    //        dialog.setButton(AlertDialog.BUTTON_POSITIVE, "Ok",
    //                new DialogInterface.OnClickListener() {
    //                    public void onClick(DialogInterface dialog, int which) {
    //                        if (finish) {
    //                            ((Activity) mContext).finish();
    //                        }
    //                    }
    //                });
    //
    //        TextView mTvName = (TextView) dialog.findViewById(R.id.tv_name);
    //        TextView mTvBookingNumber = (TextView) dialog.findViewById(R.id.tv_booking_number);
    //        TextView mTvServiceType = (TextView) dialog.findViewById(R.id.tv_service_type);
    //        TextView mTvDistrict = (TextView) dialog.findViewById(R.id.tv_district);
    //        TextView mTvCnic = (TextView) dialog.findViewById(R.id.tv_cnic);
    //        TextView mTvDate = (TextView) dialog.findViewById(R.id.tv_date);
    //        TextView mTvStatus = (TextView) dialog.findViewById(R.id.tv_status);
    //        ImageView mIvStatus = (ImageView) dialog.findViewById(R.id.iv_status);
    //        TextView mTvTime = (TextView) dialog.findViewById(R.id.tv_time);
    //
    //        List<PKMServiceTypeList> serviceTypeLists = ServiceTypeList.find(ServiceTypeList.class, "app_type=?", myAppointment.getAppType());
    //        if (serviceTypeLists != null && serviceTypeLists.size() > 0) {
    //            mTvServiceType.setText(serviceTypeLists.get(0).getCompleteName());
    //        } else {
    //            mTvServiceType.setText(myAppointment.getAppType());
    //        }
    //
    //        mTvTime.setText(myAppointment.getSlotTime());
    //        mTvName.setText(myAppointment.getName());
    //        mTvBookingNumber.setText(myAppointment.getBookingNumber());
    //        mTvDistrict.setText(myAppointment.getDistrictName());
    //        mTvCnic.setText(myAppointment.getCnic());
    //        mTvDate.setText(myAppointment.getDate());
    //
    //        if (Utility.getInstance().isNetworkAvailable(mContext)) {
    //            mTvStatus.setText(myAppointment.getBookingStatus());
    //            switch (myAppointment.getBookingStatus().toLowerCase()) {
    //                case AppConstants.STATUS_EXPIRED:
    //                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_expired));
    //                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.expired));
    //                    break;
    //                case AppConstants.STATUS_COMPLETED:
    //                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_completed));
    //                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.completed));
    //                    break;
    //                case AppConstants.STATUS_IN_PROGRESS:
    //                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_inprogress));
    //                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.in_progress));
    //                    break;
    //                case AppConstants.STATUS_UPCOMING:
    //                    mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_upcoming));
    //                    mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.up_coming));
    //                    break;
    //            }
    //        } else {
    //            mTvStatus.setTextColor(mContext.getResources().getColor(R.color.st_not_available));
    //            mIvStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.no_internet));
    //            mTvStatus.setText("Not Available");
    //        }
    //
    //        dialog.show();
    //    }
    fun browseDocuments(fragment: Fragment, REQUEST_CODE_DOC: Int) {
        val mimeTypes = arrayOf("image/*", "application/pdf")
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            intent.type = if (mimeTypes.size == 1) mimeTypes.get(0) else "*/*"
            if (mimeTypes.size > 0) {
                intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }
        } else {
            var mimeTypesStr = ""
            for (mimeType: String in mimeTypes) {
                mimeTypesStr += "$mimeType|"
            }
            intent.type = mimeTypesStr.substring(0, mimeTypesStr.length - 1)
        }
        fragment.startActivityForResult(
            Intent.createChooser(intent, "ChooseFile"),
            REQUEST_CODE_DOC
        )
    }

    fun getAttachmentType(name: String, imageView: ImageView, filePath: String?) {
//        textView.setText(name);
        if (name.contains("pdf")) {
            imageView.tag = name
            //            textView.setTag(name);
//            imageView.setImageResource(R.drawable.ic_pdf_file);
        } else if (name.contains("jpg") || name.contains("jpeg") || name.contains("png")) {
            imageView.tag = name
            //            textView.setTag(name);
            if (filePath != null) {
                imageView.setImageBitmap(decodeAdjustedFileHD(filePath))
            } else {
//                imageView.setImageResource(R.drawable.ic_image);
            }
        } else if (name.contains("gif")) {
            imageView.tag = name
            //            textView.setTag(name);
//            imageView.setImageResource(R.drawable.ic_image);
        } else {
            imageView.tag = name
            //            textView.setTag(name);
//            imageView.setImageResource(R.drawable.ic_image);
        }
    }

    fun currencyFormat(amount: String?): String? {
        if (amount != null && amount.length > 0) {
            val formatter = DecimalFormat("###,###,##0.00")
            return formatter.format(amount.toDouble())
        } else {
            return amount
        }
    }

    fun currencyFormatWithCountry(amount: String?): String? {
        if (amount != null && amount.length > 0) {
            val amountLong = amount.toDouble()
            val COUNTRY = "PK"
            val LANGUAGE = "en"
            val format = NumberFormat.getCurrencyInstance(Locale(LANGUAGE, COUNTRY))
            val currencySymbol = format.format(0).replace("0", "")
            return format.format(amountLong).replace(currencySymbol, "$currencySymbol. ")
        } else {
            return amount
        }
    }

    fun setClipboard(context: Context, text: String?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.HONEYCOMB) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.text = text
        } else {
            val clipboard =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = ClipData.newPlainText("PSID copied.", text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "PSID copied", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUrl(context: Context, url: String?) {
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(browserIntent)
    }

    fun hideViewKeyboard(rootView: View, viewToHide: View) {
        rootView.viewTreeObserver.addOnGlobalLayoutListener {
            val r = Rect()
            rootView.getWindowVisibleDisplayFrame(r)
            val screenHeight = rootView.rootView.height
            // r.bottom is the position above soft keypad or device button.
            // if keypad is shown, the r.bottom is smaller than that before.
            val keypadHeight = screenHeight - r.bottom
            Log.d("Hello", "keypadHeight = $keypadHeight")
            if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                // keyboard is opened
                viewToHide.visibility = View.GONE
            } else {
                // keyboard is closed
                viewToHide.visibility = View.VISIBLE
            }
        }
    }

    fun getDeviceName(): String? {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        return if (model.toLowerCase().startsWith(manufacturer.toLowerCase())) {
            capitalize(model)
        } else {
            capitalize(manufacturer) + " " + model
        }
    }


    fun capitalize(str: String?): String? {
        return if (str == null) str else str.substring(0, 1).toUpperCase() + str.substring(1)
    }

    fun getFormatTime(time: String?): String? {
        try {
            val sdf =
                SimpleDateFormat(TIME_FORMAT)
            var date: Date? = null
            date = SimpleDateFormat(TIME_FORMAT_SERVER).parse(time)
            return sdf.format(date)
        } catch (e: ParseException) {
            e.printStackTrace()
            return time
        }
    }

    fun getUpcomingHearingDate(): String? {
        try {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DATE, 1)
            val c = calendar.time
            val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return df.format(c)
        } catch (e: Exception) {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }
    }

    fun getAllHearingDate(): String? {
        try {
            val calendar = Calendar.getInstance()
            val c = calendar.time
            val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return df.format(c)
        } catch (e: Exception) {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }
    }

    fun getAllHearingDateFormated(): String? {
        try {
            val calendar = Calendar.getInstance()
            val c = calendar.time
            val df = SimpleDateFormat(APP_DATE_FORMAT, Locale.getDefault())
            return df.format(c)
        } catch (e: Exception) {
            return SimpleDateFormat(APP_DATE_FORMAT, Locale.getDefault()).format(Date())
        }
    }

    fun getCurrentDateTime(): String? {
        try {
            val calendar = Calendar.getInstance()
            val c = calendar.time
            val df = SimpleDateFormat(DATE_FORMAT_1, Locale.getDefault())
            return df.format(c)
        } catch (e: Exception) {
            return SimpleDateFormat(DATE_FORMAT_1, Locale.getDefault()).format(Date())
        }
    }

    fun getCurrentDateTimeShort(dateStr: String?): String? {
        try {
            val format = SimpleDateFormat(DATE_FORMAT_1)
            val date = format.parse(dateStr)
            val formatterOut =
                SimpleDateFormat(APP_DATE_FORMAT)
            return formatterOut.format(date)
        } catch (e: Exception) {
            return SimpleDateFormat(APP_DATE_FORMAT, Locale.getDefault())
                .format(Date())
        }
    }

    fun getDateWithAmPm(dateStr: String?): String? {
        try {
            val format = SimpleDateFormat(DATE_FORMAT_1)
            val date = format.parse(dateStr)
            val formatterOut =
                SimpleDateFormat(APP_DATE_FORMAT_2)
            return formatterOut.format(date)
        } catch (e: Exception) {
            return SimpleDateFormat(APP_DATE_FORMAT, Locale.getDefault())
                .format(Date())
        }
    }

    fun getValue(value: String?): String? {
        return if (value != null && !value.isEmpty()) {
            value
        } else {
            "Not Available"
        }
    }

    fun getDateValue(value: String?): String? {
        if (value != null && !value.isEmpty()) {
            return if (value.replace("-".toRegex(), "").matches(Regex("^[01]+$"))) {
                "Not Available"
            } else {
                value
            }
        } else {
            return "Not Available"
        }
    }

    fun getServerValue(value: String?): String? {
        return if (value != null && !value.isEmpty()) {
            value
        } else {
            ""
        }
    }

    fun openAttachment(mContext: Context, name: String) {
        if (name.endsWith(".pdf")) {
            //Open link in browser
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(name))
            mContext.startActivity(browserIntent)
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
            //Open image
            showDialogPreview(mContext, name)
        } else if (name.contains(".gif")) {
            //Open link in browser
        } else {
            //Open link in browser
        }
    }

    fun setImage(filePath: String?, imageView: ImageView) {
        imageView.requestFocus()
        val bitmap: Bitmap? = decodeAdjustedFileHD(filePath)
        imageView.setImageBitmap(bitmap)
    }

    fun showDialogPreview(context: Context?, filePath: String) {
        val dialog = Dialog(context!!)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.preview_dialog)
        val imageCancel = dialog.findViewById<ImageView>(R.id.iv_preview)
        if (filePath.contains("https://")) {
            //Load from server
            UtilityImageLoader.showImageRectangle(imageCancel, filePath)
        } else {
            //Load from local storage
            setImage(filePath, imageCancel)
        }
        dialog.show()
    }

    fun convertDateToLong(date: String?): Long {
        if (date == null || date.equals(DATE_FORMAT_1, ignoreCase = true)) {
            return 0
        }
        val sdf = SimpleDateFormat(DATE_FORMAT_1)
        var dateObject: Date? = null
        try {
            dateObject = sdf.parse(date)
            return if (dateObject != null) {
                dateObject.time
            } else {
                0
            }
        } catch (e: ParseException) {
            e.printStackTrace()
            try {
                return date.toLong()
            } catch (ex: Exception) {
                return 0
            }
        }
    }

    fun getTimeEstimationNew(date: String, statTime: Long): String? {
        var statTime = statTime
        statTime = statTime / 1000
        var timeRemainingStr = ""
        try {
            val currentTime = System.currentTimeMillis() / 1000
            var timeRemaining = currentTime - statTime
            timeRemaining = timeRemaining * SECOND
            if (timeRemaining < 0) {
                // timeRemainingStr = "Just Now";
                timeRemainingStr = "1 min ago"
                return timeRemainingStr
            }
            if (timeRemaining < MINT) {
                val sec: Long = timeRemaining / SECOND
                timeRemainingStr = String.format(
                    "%d "
                            + if (sec > 1) "sec ago" else "sec ago", sec
                )
            } else if (timeRemaining < HOUR) {
                val mint: Long = timeRemaining / MINT
                timeRemainingStr = String.format(
                    ("%d "
                            + (if (mint > 1) "min ago" else "min ago")), mint
                )
            } else if (timeRemaining < DAY) {
                val hours: Long = timeRemaining / HOUR
                timeRemainingStr = String.format(
                    ("%d "
                            + (if (hours > 1) "hours ago" else "hour ago")), hours
                )
            } else if (timeRemaining < WEEK) {
                val days: Long = timeRemaining / DAY
                if (days == 1L) {
                    timeRemainingStr = "Yesterday"
                    if (timeRemainingStr != "Yesterday") {
                        timeRemainingStr = "$timeRemainingStr ago"
                    }
                } else {
                    timeRemainingStr = date
                }
            } else {
                timeRemainingStr = date
            }
        } catch (exception: Exception) {
        }
        return timeRemainingStr
    }

    fun openPlayStore(context: Context) {
        val appPackageName = context.packageName // getPackageName() from Context or Activity object
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$appPackageName")
                )
            )
        } catch (anfe: ActivityNotFoundException) {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName")
                )
            )
        }
    }
}