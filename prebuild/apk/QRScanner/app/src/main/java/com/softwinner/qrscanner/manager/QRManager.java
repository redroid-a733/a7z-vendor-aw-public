package com.softwinner.qrscanner.manager;

import android.content.Context;
import android.media.Image;
import android.util.Log;
import android.util.Pair;

import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.softwinner.qrscanner.R;
import com.softwinner.qrscanner.data.ResultDataType;
import com.softwinner.qrscanner.model.ResultModel;
import com.softwinner.qrscanner.util.CameraHelper;

import java.util.List;

/**
 * Created by
 *
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/9/6 16:04
 */
public class QRManager implements CameraHelper.Callback {
    private Context mContext = null;
    public static final String TAG = "QRManager";

    public QRManager(Context context) {
        mContext = context;
    }

    private String getResValue(int resId) {
        return mContext.getString(resId) + ": ";
    }

    private String getResValueWithSpace(int resId) {
        return " " + getResValue(resId);
    }

    @Override
    public void handleImage(Image image) {
        BarcodeScanning.getClient().process(InputImage.fromMediaImage(image, 0))
                .addOnSuccessListener(barcodes -> {
                    if (barcodes.isEmpty()) return;
                    StringBuilder sb = new StringBuilder();
                    ResultModel resultModel = new ResultModel();
                    for (Barcode barcode: barcodes) {
                        int valueType = barcode.getValueType();
                        Log.w(TAG, "valueType: " + valueType);
                        // See API reference for complete list of supported types
                        switch (valueType) {
                            case Barcode.TYPE_WIFI:
                                Barcode.WiFi wifi = barcode.getWifi();
                                String ssid = barcode.getWifi().getSsid();
                                String password = barcode.getWifi().getPassword();
                                int type = barcode.getWifi().getEncryptionType();
                                sb.append("ssid: ").append(ssid).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_password)).append(password).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_type)).append(type);
                                resultModel.setType(ResultDataType.TYPE_WIFI);
                                break;
                            case Barcode.TYPE_URL:
                                String title = barcode.getUrl().getTitle();
                                String url = barcode.getUrl().getUrl();
                                sb.append(getResValue(R.string.qr_code_parse_title)).append(title).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_url)).append(url);
                                resultModel.setType(ResultDataType.TYPE_URI);
                                resultModel.setUri(url);
                                break;
                            case Barcode.TYPE_CALENDAR_EVENT:
                                String description =  barcode.getCalendarEvent().getDescription();
                                Barcode.CalendarDateTime start =  barcode.getCalendarEvent().getStart();
                                Barcode.CalendarDateTime end =  barcode.getCalendarEvent().getEnd();
                                String location =  barcode.getCalendarEvent().getLocation();
                                String organizer =  barcode.getCalendarEvent().getOrganizer();
                                String status =  barcode.getCalendarEvent().getStatus();
                                String summary = barcode.getCalendarEvent().getSummary();
                                sb.append(getResValue(R.string.qr_code_parse_description)).append(description).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_start_time)).append(getInfoFormCalendar(start)).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_end_time)).append(getInfoFormCalendar(end)).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_address)).append(location).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_organizer)).append(organizer).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_status)).append(status).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_summary)).append(summary);
                                break;
                            case Barcode.TYPE_CONTACT_INFO:
                                List<Barcode.Address> addresses = barcode.getContactInfo().getAddresses();
                                StringBuilder address = new StringBuilder();
                                if (addresses.size() > 0) {
                                    for (Barcode.Address item : addresses) {
                                        StringBuilder addressLines = new StringBuilder();
                                        for (String addressLine : item.getAddressLines()) {
                                            addressLines.append(addressLine);
                                        }
                                        address.append(getResValue(R.string.qr_code_parse_type)).append(item.getType())
                                                .append(getResValueWithSpace(R.string.qr_code_parse_address)).append(addressLines).append("\n");
                                    }
                                }
                                List<Barcode.Email> emails = barcode.getContactInfo().getEmails();
                                StringBuilder email = new StringBuilder();
                                if (emails.size() > 0) {
                                    for (Barcode.Email item : emails) {
                                        email.append(getResValue(R.string.qr_code_parse_subject)).append(item.getSubject())
                                                .append(getResValueWithSpace(R.string.qr_code_parse_body)).append(item.getBody())
                                                .append(getResValueWithSpace(R.string.qr_code_parse_type)).append(item.getType())
                                                .append(getResValueWithSpace(R.string.qr_code_parse_address)).append(item.getAddress()).append("\n");
                                    }
                                }
                                Barcode.PersonName name = barcode.getContactInfo().getName();
                                String organization = barcode.getContactInfo().getOrganization();
                                List<Barcode.Phone> phones = barcode.getContactInfo().getPhones();
                                StringBuilder phone = new StringBuilder();
                                if (phones.size() > 0) {
                                    for (Barcode.Phone item : phones) {
                                        phone.append(getResValue(R.string.qr_code_parse_type)).append(item.getType())
                                                .append(getResValueWithSpace(R.string.qr_code_parse_number)).append(item.getNumber()).append("\n");
                                    }
                                }
                                String ciTitle = barcode.getContactInfo().getTitle();
                                List<String> urls = barcode.getContactInfo().getUrls();
                                StringBuilder ciUrl = new StringBuilder();
                                if (urls.size() > 0) {
                                    for (String item : urls) {
                                        ciUrl.append(item).append("\n");
                                    }
                                }

                                sb.append(getResValue(R.string.qr_code_parse_address)).append(address)
                                        .append(getResValueWithSpace(R.string.qr_code_parse_email)).append(email)
                                        .append(getResValueWithSpace(R.string.qr_code_parse_name)).append(name).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_organization)).append(organization).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_phone)).append(phone)
                                        .append(getResValueWithSpace(R.string.qr_code_parse_title)).append(ciTitle).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_urls)).append(ciUrl);
                                break;
                            case Barcode.TYPE_DRIVER_LICENSE:
                                String addressCity = barcode.getDriverLicense().getAddressCity();
                                String addressState = barcode.getDriverLicense().getAddressState();
                                String addressStreet = barcode.getDriverLicense().getAddressStreet();
                                String addressZip = barcode.getDriverLicense().getAddressZip();
                                String birthDate = barcode.getDriverLicense().getBirthDate();
                                String documentType = barcode.getDriverLicense().getDocumentType();
                                String expiryDate = barcode.getDriverLicense().getExpiryDate();
                                String firstName = barcode.getDriverLicense().getFirstName();
                                String middleName = barcode.getDriverLicense().getMiddleName();
                                String lastName = barcode.getDriverLicense().getLastName();
                                String gender = barcode.getDriverLicense().getGender();
                                String issueDate = barcode.getDriverLicense().getIssueDate();
                                String issuingCountry = barcode.getDriverLicense().getIssuingCountry();
                                String licenseNumber = barcode.getDriverLicense().getLicenseNumber();
                                sb.append(getResValue(R.string.qr_code_parse_address_city)).append(addressCity).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_address_state)).append(addressState).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_address_street)).append(addressStreet).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_address_zip)).append(addressZip).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_birth_date)).append(birthDate).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_document_type)).append(documentType).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_expiry_date)).append(expiryDate).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_first_name)).append(firstName).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_middle_name)).append(middleName).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_last_name)).append(lastName).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_gender)).append(gender).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_issue_date)).append(issueDate).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_issuing_country)).append(issuingCountry).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_license_number)).append(licenseNumber);
                                break;
                            case Barcode.TYPE_GEO:
                                double latitude = barcode.getGeoPoint().getLat();
                                double longitude = barcode.getGeoPoint().getLng();
                                sb.append(getResValue(R.string.qr_code_parse_latitude)).append(latitude).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_longitude)).append(longitude);
                                break;
                            case Barcode.TYPE_PHONE:
                                Barcode.Phone bcPhone = barcode.getPhone();
                                String number = bcPhone.getNumber();
                                int phoneType = bcPhone.getType();
                                sb.append(getResValue(R.string.qr_code_parse_type)).append(phoneType)
                                        .append(getResValue(R.string.qr_code_parse_number)).append(number);
                                break;
                            case Barcode.TYPE_SMS:
                                Barcode.Sms sms = barcode.getSms();
                                String phoneNumber = sms.getPhoneNumber();
                                String message = sms.getMessage();
                                sb.append(getResValue(R.string.qr_code_parse_phone)).append(phoneNumber).append("\n")
                                        .append(getResValue(R.string.qr_code_parse_message)).append(message);
                                break;
                            case Barcode.TYPE_ISBN:
                            case Barcode.TYPE_PRODUCT:
                                sb.append(getResValue(R.string.qr_code_parse_product)).append(" ").append(barcode.getDisplayValue());
                                break;
                            case Barcode.TYPE_TEXT:
                                sb.append(getResValue(R.string.qr_code_parse_text)).append(" ").append(barcode.getDisplayValue());
                                break;
                            case Barcode.TYPE_UNKNOWN:
                            default:
                                sb.append(getResValue(R.string.qr_code_parse_unknow));
                        }
                    }
                    resultModel.setShowResult(sb);
                    mCallback.parseSuccess(resultModel);
                })
                .addOnFailureListener(e -> {
                    // no need do anything
                });
    }

    private String getInfoFormCalendar(Barcode.CalendarDateTime  calendarDateTime) {
        String info = "";
        if (calendarDateTime != null) {
            info += calendarDateTime.isUtc() ? "UTC" : ""
                    + calendarDateTime.getHours() + ":"
                    + calendarDateTime.getMinutes() + ":"
                    + calendarDateTime.getSeconds() + " "
                    + calendarDateTime.getYear() + "-"
                    + calendarDateTime.getMonth() + "-"
                    + calendarDateTime.getDay() + " ";
        }
        return info;
    }

    private Callback mCallback = null;

    public void setCallback(Callback callback) {
        mCallback = callback;
    }

    public interface Callback {
        public void parseSuccess(ResultModel resultModel);
    }
}
