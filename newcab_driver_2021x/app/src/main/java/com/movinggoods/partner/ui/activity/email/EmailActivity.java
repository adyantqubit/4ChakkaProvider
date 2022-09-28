package com.movinggoods.partner.ui.activity.email;

import android.app.AlertDialog;
import android.content.Intent;

import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.iid.FirebaseInstanceId;

import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.movinggoods.partner.BuildConfig;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.SharedHelper;
import com.movinggoods.partner.data.network.model.ForgotResponse;
import com.movinggoods.partner.data.network.model.ForgotResponse1;
import com.movinggoods.partner.data.network.model.User;
import com.movinggoods.partner.ui.activity.main.MainActivity;

import com.movinggoods.partner.ui.activity.regsiter.RegisterActivity;
import com.movinggoods.partner.ui.activity.reset_password.ResetActivity;
import com.movinggoods.partner.ui.activity.social.GoogleActivity;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import es.dmoral.toasty.Toasty;

public class EmailActivity extends BaseActivity implements EmailIView, GoogleApiClient.OnConnectionFailedListener  {

    @BindView(R.id.email)
    EditText email;
    @BindView(R.id.sign_up)
    TextView signUp;
    @BindView(R.id.next)
    FloatingActionButton next;
    @BindView(R.id.pass)
    EditText pass;
    String num="";

    @BindView(R.id.google_Login)
    ImageView google_Login;
    @BindView(R.id.resend_otp)
    TextView resendOtp;
    @BindView(R.id.login_options)
    RadioGroup loginOptions;


    String OTP="";
    private FirebaseAuth mAuth;
    private String verificationId;
    String monile0 ,Email0 ;

    public static boolean isResendActive=false;
    public static String phoneAuthverificationId;
    public static PhoneAuthProvider.ForceResendingToken mResendToken=null;

    private GoogleSignInClient mGoogleSignInClient;
    private GoogleApiClient googleApiClient;
    private static final int RC_SIGN_IN = 1;

    EmailIPresenter presenter = new EmailPresenter();


    @Override
    public int getLayoutId() {
        return R.layout.activity_email;
    }

    @Override
    public void initView() {
        ButterKnife.bind(this);
        presenter.attachView(this);
        //((TextInputLayout)findViewById(R.id.textInputLayout)).setHint("Phone number");

        /**
         * Added by- Ashish on 16-09-2022
         * Issue No- 4CH-E04
         * Reason- driver should get OTP on mobile number
         */
        mAuth = FirebaseAuth.getInstance();
        /**
         * End of code addition
         */
        GoogleSignInOptions gso =  new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        googleApiClient=new GoogleApiClient.Builder(this)
                .enableAutoManage(this,this)
                .addApi(Auth.GOOGLE_SIGN_IN_API,gso)
                .build();
        presenter.attachView(this);

        findViewById(R.id.imageView2).setOnClickListener(view -> {
            /**
             * Added by- Ashish on 16-09-2022
             * Issue No- 4CH-E04
             * Reason- driver should get OTP on mobile number
             */
            pass.setHint("Enter Password");
            pass.setText("");
            isResendActive=true;
            loginOptions.setVisibility(View.INVISIBLE);
            resendOtp.setVisibility(View.INVISIBLE);
            isResendActive=true;
            if(email.getError()!=null && !email.getError().toString().isEmpty()){
                email.setError(null);
                loginOptions.check(R.id.login_options_otp);
            }
            /**
             * End of code addition
             */
            /**
             * Added by Manisha date-25/09/2022
             * Issue - CHAKKA-90
             * Remove error message when we click on other options or textfields
             */
            if(pass.getError()!=null && !pass.getError().toString().isEmpty()){
                pass.setError(null);
            }
            /**
             * End of added code
             */
            ((TextInputLayout)findViewById(R.id.textInputLayout)).setHint("Email");
            ((EditText)findViewById(R.id.email)).setText("");
            ((ImageView)findViewById(R.id.imageView)).setBackgroundResource(R.drawable.button_round_white);
            ((ImageView)findViewById(R.id.imageView2)).setBackgroundResource(R.drawable.button_round_accent);
            ((EditText)findViewById(R.id.email)).setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS); ;

            String pk="1";
            num=pk;

        });
        findViewById(R.id.imageView).setOnClickListener(view -> {
            /**
             * Added by- Ashish on 16-09-2022
             * Issue No- 4CH-E04
             * Reason- driver should get OTP on mobile number
             */
            loginOptions.setVisibility(View.VISIBLE);
            pass.setText("");
            pass.setHint("Enter OTP");
            loginOptions.check(R.id.login_options_otp);
            if(email.getError()!=null && !email.getError().toString().isEmpty()){
                email.setError(null);
                loginOptions.check(R.id.login_options_otp);
            }
            /**
             * End of code addition
             */
            /**
             * Added by Manisha date-25/09/2022
             * Issue - CHAKKA-90
             * Remove error message when we click on other options or textfields
             */
            if(pass.getError()!=null && !pass.getError().toString().isEmpty()){
                pass.setError(null);
            }
            /**
             * End of added code
             */
            ((TextInputLayout)findViewById(R.id.textInputLayout)).setHint("Phone number");
            ((EditText)findViewById(R.id.email)).setText("");
            ((ImageView)findViewById(R.id.imageView)).setBackgroundResource(R.drawable.button_round_accent);
            ((ImageView)findViewById(R.id.imageView2)).setBackgroundResource(R.drawable.button_round_white);
            ((EditText)findViewById(R.id.email)).setInputType(InputType.TYPE_CLASS_PHONE); ;

            String pk1="2";
            num=pk1;
        });

        /**
         * Added by- Ashish on 16-09-2022
         * Issue No- 4CH-E04
         * Reason- driver should get OTP on mobile number
         */
        int selectedId = loginOptions.getCheckedRadioButtonId();
        if (selectedId == R.id.login_options_password) {
            pass.setHint("Enter your password");
        }else{
            pass.setHint("Enter OTP");
        }

        /**
         * Added by Manisha date-25/09/2022
         * Issue - CHAKKA-90
         * Remove error message when we click on other options or textfields
         */
//        EditText txtEdit = (EditText) findViewById(R.id.edittxt);

        pass.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    pass.setError(null);
                    // code to execute when EditText loses focus
                }
            }
        });
        loginOptions.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                pass.getText().clear();
                pass.setHint(" ");
                if(checkedId==R.id.login_options_password){
                    pass.setHint("Enter your password");
                }else{
                    pass.setHint("Enter OTP");
                }
                /**
                 * Added by Manisha date-25/09/2022
                 * Issue - CHAKKA-90
                 * Remove error message when we click on other options or textfields
                 */
                if(pass.getError()!=null && !pass.getError().toString().isEmpty()){
                    pass.setError(null);
                }
                /**
                 * End of added code
                 */
            }
        });
        /**
         * End of code addition
         */

         findViewById(R.id.toolbar).setOnClickListener(view->{
             //finish();
             onBackPressed();
         });

/*        if (BuildConfig.DEBUG) {
            email.setText("partner@dragon.com");
            pass.setText("password");
        }*/
    }

    /**
     * Modified by- Ashish on 16-09-2022
     * Issue No- 4CH-E02,4CH-E04
     * Reason- driver should get OTP on mobile number and google auth implementation on driver
     */
    //@OnClick({ R.id.sign_up, R.id.next,R.id.forgot_password})
    @OnClick({ R.id.sign_up, R.id.next,R.id.forgot_password,R.id.resend_otp,R.id.google_Login})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            /**
             * Added by- Ashish on 16-09-2022
             * Issue No- 4CH-E02
             * Reason- google auth implementation on driver
             */

            case R.id.google_Login:
//                showLoading();
//                Intent intent = Auth.GoogleSignInApi.getSignInIntent(googleApiClient);
//                startActivityForResult(intent,RC_SIGN_IN);

                Intent intent=new Intent(EmailActivity.this, GoogleActivity.class);
                startActivity(intent);
                finish();
                break;
            /**
             * End of code addition
             */
            case R.id.forgot_password:

//                if (email.getText().toString().isEmpty()) {
//                    email.setError("Please enter valid email");
//                    email.requestFocus();
//                    return;
//                }
//                    showLoading();
//                    String Email01= email.getText().toString();
//                    presenter.forgotPassword1(Email01);
//
//                break;

                if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")&& email.getText().toString().isEmpty()) {
                    email.setError("Please Enter Phone number");
                    email.requestFocus();
                    loginOptions.check(R.id.login_options_otp);
                    return;
                }
                if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")&& email.getText().toString().length()!=10) {
                    email.setError("Phone number must be 10 digit long");
                    email.requestFocus();
                    loginOptions.check(R.id.login_options_otp);
                    return;
                }
                if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("email")&& email.getText().toString().isEmpty()) {
                    email.setError(getString(R.string.email_required));
                    email.requestFocus();
                    return;
                }
                if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")){
                    showLoading();
                    String Email01= email.getText().toString();
                    presenter.forgotPassword(Email01);
                    break;
                }else{
                    showLoading();
                    String Email01= email.getText().toString();
                    presenter.forgotPassword1(Email01);
                    break;
                }
            case R.id.sign_up:
                startActivity(new Intent(this, RegisterActivity.class));
                break;
            /**
             * Added by- Ashish on 16-09-2022
             * Issue No- 4CH-E04
             * Reason- driver should get OTP on mobile number
             */
            case R.id.resend_otp:
                if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")&& email.getText().toString().isEmpty()) {
                    email.setError("Please Enter Phone number");
                    email.requestFocus();
                    loginOptions.check(R.id.login_options_otp);
                    // Toasty.error(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT, true).show();
                    return;
                }
                if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")&& email.getText().toString().length()!=10) {
                    email.setError("Phone number must be 10 digit long");
                    email.requestFocus();
                    loginOptions.check(R.id.login_options_otp);
                    // Toasty.error(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT, true).show();
                    return;
                }
                Email0 = email.getText().toString();

                if(((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")){
                    showLoading();
                    isResendActive=true;
                    presenter.checkPhoneExists(Email0);
                }
                break;
            /**
             * End of code addition
             */
            case R.id.next:

                if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number") && email.getText().toString().isEmpty()) {
                        email.setError("Please Enter Phone number");
                        email.requestFocus();
                        loginOptions.check(R.id.login_options_otp);
                        return;
                    }
                    if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number") && email.getText().toString().length()!=10) {
                        email.setError("Phone number must be 10 digit long");
                        email.requestFocus();
                        loginOptions.check(R.id.login_options_otp);
                        return;
                    }
                    if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("Email") && email.getText().toString().isEmpty()) {
                        email.setError("Please Enter Email");
                        email.requestFocus();
                        loginOptions.check(R.id.login_options_otp);
                        return;
                    }
                    Email0 = email.getText().toString();
                    showLoading();
                    if(((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")){
                        //for phone login
                        int selectedId = loginOptions.getCheckedRadioButtonId();
                        if (selectedId == R.id.login_options_password) {
                            login();
                        }else{
//                            loginUsingOTP();
                            presenter.checkPhoneExists(Email0);
                        }
                    }else{
                        //for email login
                        login();
                    }

//                if (email.getText().toString().isEmpty()) {
//                    email.setError(getString(R.string.invalid_email));
//                    email.requestFocus();
//                    return;
//                }
//                /**
//                 * Modified by- Ashish on 16-09-2022
//                 * Issue No- 4CH-E04
//                 * Reason- driver should get OTP on mobile number
//                 */
//                int selectedId = loginOptions.getCheckedRadioButtonId();
//                if (selectedId == R.id.login_options_password) {
//                    login();
//                }else{
//                    loginUsingOTP();
//                }
//                /**
//                 * End of code addition
//                 */
//                break;
        }
    }


    /**
     * Added by- Ashish on 16-09-2022
     * Issue No- 4CH-E04
     * Reason- driver should get OTP on mobile number
     */
    private void sendVerificationCode(String number) {
        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(number)            // Phone number to verify
                        .setTimeout(120L, TimeUnit.SECONDS) // Timeout and unit
                        .setActivity(this)                 // Activity (for callback binding)
                        .setCallbacks(mCallBack)           // OnVerificationStateChangedCallbacks
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }
    private void resendVerificationCode(String number, PhoneAuthProvider.ForceResendingToken token) {
        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(number)       // Phone number to verify
                        .setTimeout(120L, TimeUnit.SECONDS) // Timeout and unit
                        .setActivity(this)                 // Activity (for callback binding)
                        .setCallbacks(mCallBack)          // OnVerificationStateChangedCallbacks
                        .setForceResendingToken(token)     // ForceResendingToken from callbacks
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks
            mCallBack = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        @Override
        public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {
            hideLoading();
            pass.setText(phoneAuthCredential.getSmsCode());
            signInWithCredential(phoneAuthCredential);
        }

        @Override
        public void onVerificationFailed(@NonNull FirebaseException e) {
            hideLoading();
            Toasty.error(getApplicationContext(), "Phone number is not valid!", Toast.LENGTH_LONG).show();
        }

        @Override
        public void onCodeSent(String s, PhoneAuthProvider.ForceResendingToken forceResendingToken) {
            hideLoading();
            Toasty.success(getApplicationContext(), "OTP sent to entered number", Toast.LENGTH_LONG).show();
            resendOtp.setVisibility(View.VISIBLE);
            pass.requestFocus();
            phoneAuthverificationId = s;
            mResendToken=forceResendingToken;
        }

    };

    private void signInWithCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            hideLoading();
                            otpLoginUsingPhone();
                        } else {
                            hideLoading();
                            Toasty.error(getApplicationContext(), "You entered wrong OTP!", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
    /**
     * End of code addition
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==RC_SIGN_IN){
            GoogleSignInResult result = Auth.GoogleSignInApi.getSignInResultFromIntent(data);
            handleSignInResult(result);
        }
    }
    private void handleSignInResult(GoogleSignInResult result){
        if(result.isSuccess()){
            gotoProfile();
        }else{
            try{
                hideLoading();
            }catch (Exception e){

            }
            Toast.makeText(getApplicationContext(),"Login Cancelled",Toast.LENGTH_LONG).show();
        }
    }
    private void gotoProfile(){
        Intent intent=new Intent(EmailActivity.this, GoogleActivity.class);
        startActivity(intent);
    }

    private void login() {
        hideLoading();
        /**
         * Commented by Manisha Date-11/09/2022
         */
//        if (email.getText().toString().isEmpty()) {
//            email.setError(getString(R.string.invalid_email));
//            email.requestFocus();
//           // Toasty.error(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT, true).show();
//            return;
//        }
        /**
         * End of comment
         */

        /**
         * Added by Manisha Date-11/09/2022
         * Reason - To show proper error message on phone icon or email icon selected and text field is empty
         */
        if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")&& email.getText().toString().isEmpty()) {
            email.setError("Please Enter Phone number");
            email.requestFocus();
            loginOptions.check(R.id.login_options_password);
            return;
        }
        if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")&& email.getText().toString().length()!=10) {
            email.setError("Phone number must be 10 digit long");
            email.requestFocus();
            loginOptions.check(R.id.login_options_password);
            return;
        }
        if (((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("email")&& email.getText().toString().isEmpty()) {
            /**
             * Commented by Manisha Date-15/09/2022
             */
            //email.setError(getString(R.string.invalid_email));

            /**  Added by Manisha Date-15/09/2022
            * Issue - 4ch-27
            * Reason - When email field is empty, proper message should display
            * * */
            email.setError(getString(R.string.email_required));
            email.requestFocus();
            // Toasty.error(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT, true).show();
            return;
        }
        /**
         * End of added code
         */


        if (pass.getText().toString().isEmpty()) {
            pass.setError(getString(R.string.invalid_password));
            pass.requestFocus();
            return;
        }

        /**
         * Added by Manisha Date-15/09/2022
         * Reason - To set password validation of min length 5
         */
        if (pass.getText().toString().length() < 5) {
            pass.setError(getString(R.string.invalid_password_length));
            pass.requestFocus();
            return ;
        }
        /**
         * End of added code
         */

        deviceToken = SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_TOKEN);
        deviceId = SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_ID);

        if (TextUtils.isEmpty(deviceToken))
            FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(this, new OnSuccessListener<InstanceIdResult>() {
                @Override
                public void onSuccess(InstanceIdResult instanceIdResult) {
                    deviceToken = instanceIdResult.getToken();
                    SharedHelper.putKeyFCM(EmailActivity.this, Constants.SharedPref.DEVICE_TOKEN, deviceToken);
                }
            });

        if (TextUtils.isEmpty(deviceId)) {
            deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            SharedHelper.putKeyFCM(this, Constants.SharedPref.DEVICE_ID, deviceId);
        }

        HashMap<String, Object> map = new HashMap<>();
        map.put("email", email.getText().toString());
        map.put("password", pass.getText().toString());
        map.put("device_id", deviceId);
        map.put("device_type", BuildConfig.DEVICE_TYPE);
        map.put("device_token", deviceToken);
        presenter.login(map);
        showLoading();
    }

    /**
     * Added by- Ashish on 16-09-2022
     * Issue No- 4CH-E04
     * Reason- driver should get OTP on mobile number
     */
    private void loginUsingOTP() {
        hideLoading();
        try {
            if (email.getText().toString().isEmpty()) {
                if(((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")){
                    email.setError(getString(R.string.invalid_phone));
                }else{
                    email.setError(getString(R.string.invalid_email));
                }
                email.requestFocus();
                return;
            }
            if (pass.getText().toString().isEmpty()) {
                pass.setError("Please Enter OTP");
                pass.requestFocus();
                return;
            }
            if (pass.getText().toString().length() !=6) {
                pass.setError("OTP must be six digits long");
                pass.requestFocus();
                return ;
            }
            if(((TextInputLayout)findViewById(R.id.textInputLayout)).getHint().toString().equalsIgnoreCase("phone number")){
                showLoading();
                verifyOTPOnPhone();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void verifyOTPOnPhone() {
        verifyCode(phoneAuthverificationId,pass.getText().toString().trim());
    }

    private void verifyCode(String code,String otp) {
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(code, otp);
        signInWithCredential(credential);
    }

    private void otpLoginUsingPhone(){

        deviceToken = SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_TOKEN);
        deviceId = SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_ID);

        if (TextUtils.isEmpty(deviceToken))
            FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(this, new OnSuccessListener<InstanceIdResult>() {
                @Override
                public void onSuccess(InstanceIdResult instanceIdResult) {
                    deviceToken = instanceIdResult.getToken();
                    SharedHelper.putKeyFCM(EmailActivity.this, Constants.SharedPref.DEVICE_TOKEN, deviceToken);
                }
            });

        if (TextUtils.isEmpty(deviceId)) {
            deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            SharedHelper.putKeyFCM(this, Constants.SharedPref.DEVICE_ID, deviceId);
        }

        HashMap<String, Object> map = new HashMap<>();
        map.put("username", email.getText().toString());
        map.put("device_id", deviceId);
        map.put("device_type", BuildConfig.DEVICE_TYPE);
        map.put("device_token", deviceToken);

        showLoading();
        presenter.loginUsingOTPOnPhone(map);
    }

    @Override
    public void onPhoneSuccess(JsonObject msg) {
        hideLoading();
        if(msg.has("exists")){
            JsonElement json = msg.get("exists");
            String exists = json.getAsString();
            if(exists.equalsIgnoreCase("yes")) {

                if(phoneAuthverificationId==null || phoneAuthverificationId.trim().equalsIgnoreCase("") || phoneAuthverificationId.trim().isEmpty()){
                    showLoading();
                    //if verification id is not initialized then use firebase to initialize verification id and generate otp
                    sendVerificationCode("+91" + Email0);

                }else{
                    resendOtp.setVisibility(View.VISIBLE);
                    if(isResendActive){
                        if(mResendToken!=null) {
                            showLoading();
                            isResendActive=false;
                            resendVerificationCode("+91" + Email0, mResendToken);
                        }
                    }else {
                        loginUsingOTP();
                    }
                }
            }
            else{
                Toasty.info(getApplicationContext(),"Your phone number is not registered. Please register first!").show();
                loginOptions.check(R.id.login_options_otp);
            }
        }
    }

    @Override
    public void onSuccess(User user)
    {
       if(user.getBlock()==1){
           hideLoading();
           Toasty.error(activity(),"Your account is blocked,please contact to administrations",Toast.LENGTH_SHORT).show();
       }else{
           hideLoading();
           SharedHelper.putKey(this, Constants.SharedPref.ACCESS_TOKEN, user.getAccessToken());
           SharedHelper.putKey(this, Constants.SharedPref.USER_ID,
                   String.valueOf(user.getId()));
           SharedHelper.putKey(this, Constants.SharedPref.LOGGGED_IN, "true");
           Toasty.success(activity(), getString(R.string.login_out_success), Toast.LENGTH_SHORT).show();
           ResetActivity.mResendToken=null;
           startActivity(new Intent(this, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
           finish();
       }

    }
    /**
     * End of code addition
     */
    @Override
    public void onSuccess(ForgotResponse forgotResponse) {
        hideLoading();
//        SharedHelper.putKey(this, Constants.SharedPref.TXT_EMAIL, email.getText().toString());
//        SharedHelper.putKey(this, Constants.SharedPref.OTP, String.valueOf(forgotResponse.getProvider().getOtp()));
        SharedHelper.putKey(this, "id", String.valueOf(forgotResponse.getProvider().getId()));
        SharedHelper.putKey(this, "requestMode", "phone");
        SharedHelper.putKey(this, "phoneNo", email.getText().toString());
        startActivity(new Intent(this, ResetActivity.class));
        finish();
    }

    @Override
    public void onSuccess(ForgotResponse1 object1) {

        hideLoading();
        Toasty.success(this, object1.getMessage(), Toast.LENGTH_SHORT, true).show();
        SharedHelper.putKey(this, "TXTEMAIL", email.getText().toString());
        SharedHelper.putKey(this, "OTP", String.valueOf(object1.getProvider().getOtp()));
        SharedHelper.putKey(this, "id", String.valueOf(object1.getProvider().getId()));
        SharedHelper.putKey(this, "requestMode", "email");
        startActivity(new Intent(this, ResetActivity.class));
        finish();
    }


    @Override
    public void onError(Throwable e) {
        //TAG = "PasswordActivity";
        Log.d("EmailActivity","Ashish - "+e.getMessage());
        onErrorBase(e);
        /**
         * Commented by- Ashish on 27-06-2022
         * Reason- We are already handling and displaying the error on onErrorBase()
         */
        //Toasty.error(this, e.getMessage(), Toast.LENGTH_SHORT, true).show();
        /**
         * End of comment.
         */

    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
