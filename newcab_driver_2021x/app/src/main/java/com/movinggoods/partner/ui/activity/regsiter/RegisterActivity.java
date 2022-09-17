package com.movinggoods.partner.ui.activity.regsiter;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.facebook.accountkit.Account;
import com.facebook.accountkit.AccountKit;
import com.facebook.accountkit.AccountKitCallback;
import com.facebook.accountkit.AccountKitError;
import com.facebook.accountkit.AccountKitLoginResult;
import com.facebook.accountkit.PhoneNumber;
import com.facebook.accountkit.ui.AccountKitActivity;
import com.facebook.accountkit.ui.AccountKitConfiguration;
import com.facebook.accountkit.ui.LoginType;
import com.google.firebase.iid.FirebaseInstanceId;
import com.movinggoods.partner.BuildConfig;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.SharedHelper;
import com.movinggoods.partner.common.Utilities;
import com.movinggoods.partner.data.network.model.City;
import com.movinggoods.partner.data.network.model.ServiceType;
import com.movinggoods.partner.data.network.model.SettingsResponse;
import com.movinggoods.partner.data.network.model.State;
import com.movinggoods.partner.data.network.model.User;
import com.movinggoods.partner.ui.activity.main.MainActivity;
import com.movinggoods.partner.ui.countrypicker.Country;
import com.movinggoods.partner.ui.countrypicker.CountryPicker;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import es.dmoral.toasty.Toasty;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

import static com.movinggoods.partner.common.Constants.APP_REQUEST_CODE;

public class RegisterActivity extends BaseActivity implements RegisterIView {

    @BindView(R.id.back)
    ImageView back;
    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.txtEmail)
    EditText txtEmail;
    @BindView(R.id.txtFirstName)
    EditText txtFirstName;
    @BindView(R.id.txtLastName)
    EditText txtLastName;
    @BindView(R.id.txtPassword)
    EditText txtPassword;
    @BindView(R.id.txtConfirmPassword)
    EditText txtConfirmPassword;
    @BindView(R.id.chkTerms)
    CheckBox chkTerms;
    @BindView(R.id.spinnerServiceType)
    AppCompatSpinner spinnerServiceType;
    @BindView(R.id.txtVehicleModel)
    EditText txtVehicleModel;
    @BindView(R.id.txtVehicleNumber)
    EditText txtVehicleNumber;
    @BindView(R.id.lnrReferralCode)
    LinearLayout lnrReferralCode;
    @BindView(R.id.txtReferalCode)
    EditText txtReferalCode;
    @BindView(R.id.countryImage)
    ImageView countryImage;
    @BindView(R.id.countryNumber)
    TextView countryNumber;
    @BindView(R.id.phoneNumber)
    EditText phoneNumber;
    @BindView(R.id.sexy_spinner)
    AppCompatSpinner sexy_Spinner;
    @BindView(R.id.Bob)
    TextView Dob;
    DatePickerDialog picker;

    private String countryDialCode = "+91";
    private String countryCode = "in";
    private CountryPicker mCountryPicker;

    private RegisterPresenter presenter;
    private int selected_pos = 1;
    private List<ServiceType> lstServiceTypes = new ArrayList<>();
    private List<City> lstCities = new ArrayList<>();

    private ArrayAdapter<State> stateArrayAdapter;
    private ArrayAdapter<City> cityArrayAdapter;
    private ArrayAdapter<String> dataAdapter;

    private boolean isEmailAvailable = true;
    private boolean isPhoneNumberAvailable = true;
	/**
	* Added by Ashish
	* Reason- To add min and max age functionality
	*/
    private int days;
    private int months;
    private int years;
    private int max_age;
    private int min_age;
	/**
	* End of comment
	*/
    @Override
    public int getLayoutId() {
        return R.layout.activity_register;
    }

    @Override
    public void initView() {

        TextView termsLink = findViewById(R.id.tv_terms_link);
        termsLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String link = "https://jibouti.yaan.com/privacy";
                Intent myIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                startActivity(myIntent);
            }
        });

        ButterKnife.bind(this);
        presenter = new RegisterPresenter();
        presenter.attachView(this);
        presenter.getSettings();

        lnrReferralCode.setVisibility(View.GONE);
        setupSpinnerCities();
        spinnerServiceType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selected_pos = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        clickFunctions();

        setCountryList();


        Dob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                final Calendar cldr = Calendar.getInstance();
                /**
				* Added by Ashish
				* Reason- To add min and max age functionality
				*/
                int currentDay = cldr.get(Calendar.DAY_OF_MONTH);
                int currentMonth = cldr.get(Calendar.MONTH);
                int currentYear = cldr.get(Calendar.YEAR);
                max_age=60;
                min_age=18;
                /**
                * End of code addition
                */
                // date picker dialog
                picker = new DatePickerDialog(RegisterActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                                Dob.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year);

								/** Changed by- Ashish on 08-06-2022
								 *  Reason- performed the age calculation here.
								 */
                                days=currentDay-dayOfMonth;
                                months=currentMonth-dayOfMonth;
                                years=currentYear-year;
                                if(!(days>=0)){
                                    months--;
                                    if(!(months>=0)) {
                                        years--;
                                    }
                                }

                                if(years<0){
                                    years=0;
                                }
								/**
								 *  Code changes completed here.
								 */
                            }
                            /**
                            * Commented by Ashish
                            */
                            //}, year, month, day);
							/**
                            * End of comment
                            */
							 /**
							 * Changed by- Ashish on 08-06-2022
							 */
                        }, currentYear, currentMonth, currentDay);
                picker.getDatePicker().setMaxDate(System.currentTimeMillis());
                picker.show();



            }
        });



//        if (BuildConfig.DEBUG) {
//            txtEmail.setText("netopvh.dev@hotmail.com");
//            txtFirstName.setText("Angelo");
//            txtLastName.setText("Neto");
//            txtVehicleModel.setText("Golf");
//            txtVehicleNumber.setText("NBC5214");
//            phoneNumber.setText("69993148701");
//            txtPassword.setText("123456");
//            txtConfirmPassword.setText("123456");
//        }

        if (SharedHelper.getKey(this, Constants.SharedPref.DEVICE_TOKEN).isEmpty()) {
            FirebaseInstanceId.getInstance().getInstanceId().addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Log.w("PasswordActivity", "getInstanceId failed", task.getException());
                    return;
                }
                Log.d("FCM_TOKEN", task.getResult().getToken());

                SharedHelper.putKey(RegisterActivity.this, Constants.SharedPref.DEVICE_TOKEN, task.getResult().getToken());
            });
        }

        @SuppressLint("HardwareIds")
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);

        SharedHelper.putKeyFCM(RegisterActivity.this, Constants.SharedPref.DEVICE_ID, deviceId);
    }

    private void setCountryList() {
        mCountryPicker = CountryPicker.newInstance("Select Country");
        List<Country> countryList = Country.getAllCountries();
        countryDialCode = countryList.get(0).getDialCode();
        countryImage.setImageResource(countryList.get(0).getFlag());
        //Collections.sort(countryList, (s1, s2) -> s1.getName().compareToIgnoreCase(s2.getName()));
        mCountryPicker.setCountriesList(countryList);

        setListener();
    }

    private void setListener() {
        mCountryPicker.setListener((name, code, dialCode, flagDrawableResID) -> {
            countryNumber.setText(dialCode);
            countryDialCode = dialCode;
            countryImage.setImageResource(flagDrawableResID);
            mCountryPicker.dismiss();
        });

        countryImage.setOnClickListener(v -> mCountryPicker.show(getSupportFragmentManager(), "COUNTRY_PICKER"));

        countryNumber.setOnClickListener(v -> mCountryPicker.show(getSupportFragmentManager(), "COUNTRY_PICKER"));

        getUserCountryInfo();
    }

    private void getUserCountryInfo() {
        Country country = getDeviceCountry(RegisterActivity.this);
        countryImage.setImageResource(country.getFlag());
        countryNumber.setText(country.getDialCode());
        countryDialCode = country.getDialCode();
        countryCode = country.getCode();
    }

    private boolean validation() {
    	/** 
    	* Added by Ashish
    	* Reason- code to check if email pattern is right
    	*/
        if (txtEmail.getText().toString().isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(txtEmail.getText().toString()).matches()) {
            txtEmail.setError(getString(R.string.invalid_email));
            txtEmail.requestFocus();
            return false;
        }
        /**
        * End of code addition
        */
        if (txtEmail.getText().toString().isEmpty()) {
            txtEmail.setError(getString(R.string.invalid_email));
            txtEmail.requestFocus();
          //  Toasty.error(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT, true).show();
            return false;
        } else if (txtFirstName.getText().toString().trim().isEmpty()) {
            txtFirstName.setError(getString(R.string.invalid_first_name));
            txtFirstName.requestFocus();
           // Toasty.error(this, getString(R.string.invalid_first_name), Toast.LENGTH_SHORT, true).show();
            return false;
        }
        /**
         * Added by- Ashish on 15-06-2022
         * Reason- Validation to check only alphanumeric should be taken as first name.
         */
        else if(!txtFirstName.getText().toString().trim().matches( "^[a-zA-Z0-9]+$" )){
            txtFirstName.setError(getString(R.string.invalid_first_name_structure1));
            txtFirstName.requestFocus();
            return false;

        }else  if(!txtFirstName.getText().toString().trim().matches( ".*[a-zA-Z]+.*" )){
            txtFirstName.setError(getString(R.string.invalid_first_name_structure2));
            txtFirstName.requestFocus();
            return false;
        }
        /**
         * Completion of added code
         */
        else if (txtLastName.getText().toString().trim().isEmpty()) {
            txtLastName.setError(getString(R.string.invalid_last_name));
            txtLastName.requestFocus();
           // Toasty.error(this, getString(R.string.invalid_last_name), Toast.LENGTH_SHORT, true).show();
            return false;
        }
        /**
         * Added by- Ashish on 15-06-2022
         * Reason- Validation to check only alphanumeric should be taken as first name.
         */
        else if(!txtLastName.getText().toString().trim().matches( "^[a-zA-Z0-9]+$" )){
            txtLastName.setError(getString(R.string.invalid_last_name_structure1));
            txtLastName.requestFocus();
            return false;

        }else  if(!txtLastName.getText().toString().trim().matches( ".*[a-zA-Z]+.*" )){
            txtLastName.setError(getString(R.string.invalid_last_name_structure2));
            txtLastName.requestFocus();
            return false;
        }
        /**
         * Completion of added code
         */
        else if (selected_pos == -1) {
            Toasty.error(this, getString(R.string.invalid_service_type), Toast.LENGTH_SHORT, true).show();
            return false;
        } else if (txtVehicleModel.getText().toString().trim().isEmpty()) {
            txtVehicleModel.setError(getString(R.string.invalid_car_model));
            txtVehicleModel.requestFocus();
           // Toasty.error(this, getString(R.string.invalid_car_model), Toast.LENGTH_SHORT, true).show();
            return false;
        } else if (txtVehicleNumber.getText().toString().trim().isEmpty()) {
            txtVehicleNumber.setError(getString(R.string.invalid_car_number));
            txtVehicleNumber.requestFocus();
           // Toasty.error(this, getString(R.string.invalid_car_number), Toast.LENGTH_SHORT, true).show();
            return false;
        }
        /**
        * Added by Manisha Date-29/08/2022
        * Reason - To validate Vehicle number
        */
        else if (!txtVehicleNumber.getText().toString().matches("^[a-zA-Z]{2}[0-9]{2}[a-zA-Z]{1,2}[0-9]{4}$")){
            txtVehicleNumber.setError(getString(R.string.inappropriate_vehicle_number));
            txtVehicleNumber.requestFocus();
             //Toasty.error(this, getString(R.string.inappropriate_vehicle_number), Toast.LENGTH_SHORT, true).show();
            return false;
        }
        /**
         * Completion of added code
         */
        else if (Dob.getText().toString().trim().isEmpty()) {
            Dob.setError("Please enter date of birth ");
            Dob.requestFocus();
            Toasty.error(this, "Please enter date of birth ", Toast.LENGTH_SHORT, true).show();
            // Toasty.error(this, getString(R.string.invalid_car_number), Toast.LENGTH_SHORT, true).show();
            return false;
        }
        /** Added by- Ashish on 08-06-2022
         *  Reason- validation to check the age of customer that should be between 18 and 60 years.
         */
        else if(years>max_age){
            Dob.setError("Age can not be more than 60 years");
            Dob.requestFocus();
            Toasty.error(this, "Age can not be more than 60 years", Toast.LENGTH_SHORT).show();
            return false;
        }
        else if(years<min_age){
            Dob.setError("Age can not be less than 18 years");
            Dob.requestFocus();
            Toasty.error(this, "Age can not be less than 18 years", Toast.LENGTH_SHORT).show();
            return false;
        }
        /**
         * Completion of added code
         */
        else if (phoneNumber.getText().toString().trim().isEmpty()) {
            phoneNumber.setError(getString(R.string.invalid_phone_number));
            phoneNumber.requestFocus();
            //Toasty.error(this, getString(R.string.invalid_phone_number), Toast.LENGTH_SHORT).show();
            return false;
        }
        /**
         * Added by-Ashish on 15-06-2022
         * Reason- Phone no length validation implemented.
         */
        else if (phoneNumber.getText().toString().length()<10) {
            phoneNumber.setError(getString(R.string.valid_phone_number_length));
            phoneNumber.requestFocus();
            return false;
        }
        else if(!phoneNumber.getText().toString().matches( "^[0-9]+$" )){
            phoneNumber.setError("Only numeric digits are allowed on phone number");
            phoneNumber.requestFocus();
            return false;
        }
        /**
         * Completion of added code
         */
        else if (txtPassword.getText().toString().isEmpty()) {
            txtPassword.setError(getString(R.string.invalid_password));
            txtPassword.requestFocus();
            return false;
        }

        /**
         * Commented by Manisha Date-10/09/2022
         * Reason - To remove validation of Password text field
         */
//        else if ((txtPassword.getText().toString().length() < 8) || (txtPassword.getText().toString().length() > 12)) {
//            txtPassword.setError(getString(R.string.invalid_password_length));
//            txtPassword.requestFocus();
//          //  Toasty.error(this, getString(R.string.invalid_password_length), Toast.LENGTH_SHORT, true).show();
//            return false;
//        }

        /**
         * Added by Manisha Date-15/09/2022
         * Reason - To set Password length validation as min-5 max-15
         */
        else if ((txtPassword.getText().toString().length() < 5) || (txtPassword.getText().toString().length() > 15)) {
            txtPassword.setError(getString(R.string.invalid_password_length));
            txtPassword.requestFocus();
          //  Toasty.error(this, getString(R.string.invalid_password_length), Toast.LENGTH_SHORT, true).show();
            return false;
        }
        /**
         * End of added code
         */
        /**
         * Added by- Ashish on 18-06-2022
         * Reason- Code that asks user to write combination of letters,numbers, small caps,caps and special symbol
         */
//        else if (!txtPassword.getText().toString().matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,20}$" )) {
//            txtPassword.setError(getString(R.string.invalid_password_structure));
//            txtPassword.requestFocus();
//            //  Toasty.error(this, getString(R.string.invalid_password_length), Toast.LENGTH_SHORT, true).show();
//            return false;
//        }
        /**
         * End of code addition
         */

        /**
         * End of Comment by Manisha
         */

        else if (txtConfirmPassword.getText().toString().trim().isEmpty()) {
            txtConfirmPassword.setError(getString(R.string.invalid_confirm_password));
            txtConfirmPassword.requestFocus();
           // Toasty.error(this, getString(R.string.invalid_confirm_password), Toast.LENGTH_SHORT, true).show();
            return false;
        } else if (!txtPassword.getText().toString().equals(txtConfirmPassword.getText().toString())) {
             /**
              * Commented by-Ashish 18-06-2022
              * Reason- it makes toast message rather than popup message below respected input box
             */
//            Toasty.error(this, getString(R.string.password_should_be_same), Toast.LENGTH_SHORT, true).show();
            /**
             * end of comment.
             */
             /**
              * Added by-Ashish 18-06-2022
             */
            txtConfirmPassword.setError(getString(R.string.password_should_be_same));
            txtConfirmPassword.requestFocus();
            /**
             * end of code addition.
             */
            return false;
        }
        else if (!chkTerms.isChecked()) {
            chkTerms.setError(getString(R.string.please_accept_terms_conditions));
            /**
             * Added by- Ashish on 17-09-2022
             * Issue No- 4CH-44
             * Reason-  showing error message if driver does not click on t&c
             */
           Toasty.error(getApplicationContext(),getString(R.string.please_accept_terms_conditions),Toast.LENGTH_LONG).show();
            /**
             * End of code addition
             */
            chkTerms.requestFocus();
          //  Toasty.error(this, getString(R.string.please_accept_terms_conditions), Toast.LENGTH_SHORT, true).show();
            return false;
        }
        else return true;
    }

    private void showErrorMessage(EditText view, String message) {
        Toasty.error(this, message, Toast.LENGTH_SHORT).show();
        view.requestFocus();
        view.setText(null);
    }

    private void register(String countryCode, String phoneNumber) {

        Map<String, RequestBody> map = new HashMap<>();
        map.put("first_name", toRequestBody(txtFirstName.getText().toString()));
        map.put("last_name", toRequestBody(txtLastName.getText().toString()));
        map.put("email", toRequestBody(txtEmail.getText().toString()));
        map.put("mobile", toRequestBody(phoneNumber));
        map.put("gender", toRequestBody(sexy_Spinner.getSelectedItem().toString()));
        map.put("country_code", toRequestBody(countryCode));
        map.put("password", toRequestBody(txtPassword.getText().toString()));
        map.put("password_confirmation", toRequestBody(txtConfirmPassword.getText().toString()));
        map.put("device_token", toRequestBody(SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_TOKEN)));
        map.put("device_id", toRequestBody(SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_ID)));
        map.put("service_type", toRequestBody(lstServiceTypes.get(selected_pos).getId() + ""));
        map.put("service_model", toRequestBody(txtVehicleModel.getText().toString()));
        map.put("service_number", toRequestBody(txtVehicleNumber.getText().toString()));
        map.put("device_type", toRequestBody(BuildConfig.DEVICE_TYPE));
        map.put("referral_unique_id", toRequestBody(txtReferalCode.getText().toString()));
        map.put("dob", toRequestBody(Dob.getText().toString()));

        List<MultipartBody.Part> parts = new ArrayList<>();
        showLoading();
        presenter.register(map, parts);
    }

    Calendar leaveontimecalnder;
    long leaveontime;
    @OnClick({R.id.next, R.id.back, R.id.lblTerms,R.id.Bob})
    public void onViewClicked(View view) {
        switch (view.getId()) {

            case R.id.Bob:

                DatePickerDialog datePickerDialog = new DatePickerDialog(this,R.style.AlertDialogCustom, (view1, year, monthOfYear, dayOfMonth) -> {
                    Calendar calendar = Calendar.getInstance();
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, monthOfYear);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    calendar.set(Calendar.HOUR_OF_DAY, 0);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                    calendar.set(Calendar.MILLISECOND, 0);

                    leaveontimecalnder =calendar;

                    leaveontime = calendar.getTimeInMillis();
                    Dob.setText(SIMPLE_DATE_FORMAT.format(calendar.getTime()));
                }, Calendar.getInstance().get(Calendar.YEAR), Calendar.getInstance().get(Calendar.MONTH), Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();

                break;

            case R.id.next:
                if (validation()) if (Utilities.isConnected())
                    register(countryNumber.getText().toString(),phoneNumber.getText().toString());
                    //fbPhoneLogin(countryCode, countryDialCode, phoneNumber.getText().toString());
                else showAToast(getString(R.string.no_internet_connection));
                break;

            case R.id.back:
                onBackPressed();
                break;
            case R.id.lblTerms:
                showTermsConditionsDialog();
                break;
        }
    }

    private void clickFunctions() {
        txtEmail.setOnFocusChangeListener((v, hasFocus) -> {
            isEmailAvailable = true;
            if (!hasFocus && !TextUtils.isEmpty(txtEmail.getText().toString()))
                if (Patterns.EMAIL_ADDRESS.matcher(txtEmail.getText().toString()).matches())
                    presenter.verifyEmail(txtEmail.getText().toString().trim());
        });

        phoneNumber.setOnFocusChangeListener((v, hasFocus) -> {
            isPhoneNumberAvailable = true;
            if (!hasFocus && !TextUtils.isEmpty(phoneNumber.getText().toString()))
                presenter.verifyCredentials(countryDialCode, phoneNumber.getText().toString());
        });
    }

    private void showTermsConditionsDialog() {
        /**
         * Added by Ashish on 16-06-2022
         * Reason- Code to show loading animation when clicked on
         *         terms and conditions.
         */
        showLoading();
        /**
         * End of code addition
         */
        AlertDialog.Builder alert = new AlertDialog.Builder(this,R.style.AlertDialogCustom);
        alert.setTitle(getText(R.string.terms_and_conditions));
        WebView wv = new WebView(this);
        wv.loadUrl(BuildConfig.TERMS_CONDITIONS);
        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }
            /**
             * Added by- Ashish on 16-03-2022
             * Reason- Code to show loading animation until the terms and conditions are loaded.
             * @param view
             * @param url
             */

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                hideLoading();
                alert.setView(wv);
                alert.setNegativeButton("Close", (dialog, id) -> dialog.dismiss());
                alert.show();
            }
        });
        /**
         * End of Code addition
         */
        /**
        * commented by- Ashish on 16-06-2022
        * Reason- Will show loading animation until the page has been sucessfully loaded.
        */
//        alert.setView(wv);
//        alert.setNegativeButton("Close", (dialog, id) -> dialog.dismiss());
//        alert.show();
//
         /**
         * End of comment
         */
    }

    @Override
    public void onSuccess(User user) {
    	/**
    	* Commented by- Ashish
    	* Reason- shows referral code error
    	*/
        //Toasty.error(this,  user.getReferralCode(), Toast.LENGTH_SHORT, true).show();
        /**
        * End of comment
        */
        /**
    	* added by- Ashish
    	* Reason- shows correct success message
    	*/
        Toasty.success(this,getString(R.string.you_have_been_successfully_registered)).show();
		/**
        * End of comment
        */

        hideLoading();
        SharedHelper.putKey(this, Constants.SharedPref.USER_ID, String.valueOf(user.getId()));
        SharedHelper.putKey(this, Constants.SharedPref.ACCESS_TOKEN, user.getAccessToken());
        SharedHelper.putKey(this, Constants.SharedPref.LOGGGED_IN, "true");
       // Toasty.success(this, getString(R.string.register_success), Toast.LENGTH_SHORT, true).show();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    public void onSuccess(Object verifyEmail) {
        hideLoading();
        isEmailAvailable = false;
    }

    @Override
    public void onVerifyEmailError(Throwable e) {
        isEmailAvailable = true;
        showErrorMessage(txtEmail, getString(R.string.email_already_exist));
    }

    @Override
    public void onSuccess(SettingsResponse response) {
        lstServiceTypes = response.getServiceTypes();
        //lnrReferralCode.setVisibility(response.getReferral().getReferral().equalsIgnoreCase("1") ? View.VISIBLE : View.GONE);
        setupSpinner(response);
    }

    private void setupSpinner(@Nullable SettingsResponse response) {

        ArrayList<String> lstNames = new ArrayList<>(response != null ? response.getServiceTypes().size() : 0);
        if (response != null) for (ServiceType serviceType : response.getServiceTypes())
            lstNames.add(getNameResult(serviceType.getName()));


        Log.d("Result","::::::::::"+lstNames);
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, lstNames);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerServiceType.setAdapter(dataAdapter);
    }

    private void setupSpinnerCities(){

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getApplicationContext(),
                R.array.gender_list, R.layout.spinner);
        adapter.setDropDownViewResource(R.layout.spinner);
        sexy_Spinner.setAdapter(adapter);
    }

    @Override
    public void onError(Throwable e) {
        Log.d("erreerrrrr",e.getMessage());
        String l=txtReferalCode.getText().toString();
/**        Commented by- Ashish on 10-06-2022
 *         Reason- This code generates Toast indicating the user to write correct refrral code
 */
//        if (l.equals(null)){
//              hideLoading();
//              showErrorMessage(txtReferalCode, "Please enter referral code");
//              onErrorBase(e);
//          }
//         else {
//             hideLoading();
//             Toasty.error(this,"Invalid Referral Code",Toast.LENGTH_SHORT).show();
//         }

        hideLoading();

/**      Commented by- Ashish on 10-06-2022
 *       Reason - the if condition will always be true when this method is called.
 */
//        if (e != null)
            onErrorBase(e);
    }

    public void fbPhoneLogin(String strCountryCode, String strCountryISOCode, String strPhoneNumber) {
        final Intent intent = new Intent(this, AccountKitActivity.class);
        AccountKitConfiguration.AccountKitConfigurationBuilder mBuilder =
                new AccountKitConfiguration.AccountKitConfigurationBuilder(
                        LoginType.PHONE, AccountKitActivity.ResponseType.TOKEN);
        mBuilder.setReadPhoneStateEnabled(true);
        mBuilder.setReceiveSMS(true);
        PhoneNumber phoneNumber = new PhoneNumber(strCountryISOCode, strPhoneNumber, strCountryCode);
        intent.putExtra(AccountKitActivity.ACCOUNT_KIT_ACTIVITY_CONFIGURATION,
                mBuilder.setInitialPhoneNumber(phoneNumber).
                        build());
        startActivityForResult(intent, APP_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == APP_REQUEST_CODE && data != null) {
            AccountKitLoginResult loginResult = data.getParcelableExtra(AccountKitLoginResult.RESULT_KEY);
            if (!loginResult.wasCancelled()) {
                AccountKit.getCurrentAccount(new AccountKitCallback<Account>() {
                    @Override
                    public void onSuccess(Account account) {
                        Log.d("AccountKit", "onSuccess: Account Kit" + AccountKit.getCurrentAccessToken().getToken());
                        if (AccountKit.getCurrentAccessToken().getToken() != null) {
                            PhoneNumber phoneNumber = account.getPhoneNumber();
                            SharedHelper.putKey(RegisterActivity.this, Constants.SharedPref.DIAL_CODE,
                                    "+" + phoneNumber.getCountryCode());
                            SharedHelper.putKey(RegisterActivity.this, Constants.SharedPref.MOBILE,
                                    phoneNumber.getPhoneNumber());
                            register(SharedHelper.getKey(RegisterActivity.this, Constants.SharedPref.DIAL_CODE),
                                    SharedHelper.getKey(RegisterActivity.this, Constants.SharedPref.MOBILE));
                        }
                    }

                    @Override
                    public void onError(AccountKitError accountKitError) {
                        Log.e("AccountKit", "onError: Account Kit" + accountKitError);
                    }
                });
            }
        }
    }

    @Override
    public void onSuccessPhoneNumber(Object object) {
        isPhoneNumberAvailable = false;
    }

    @Override
    public void onVerifyPhoneNumberError(Throwable e) {
        isPhoneNumberAvailable = true;
        phoneNumber.setError(getString(R.string.mobile_number_already_exist));
        phoneNumber.requestFocus();
       // showErrorMessage(phoneNumber, getString(R.string.mobile_number_already_exist));
    }
}