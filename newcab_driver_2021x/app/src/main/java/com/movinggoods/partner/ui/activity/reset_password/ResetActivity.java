package com.movinggoods.partner.ui.activity.reset_password;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCanceledListener;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.SharedHelper;
import com.movinggoods.partner.ui.activity.email.EmailActivity;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import es.dmoral.toasty.Toasty;

public class ResetActivity extends BaseActivity implements ResetIView {

    @BindView(R.id.txtOTP)
    EditText txtOTP;
    @BindView(R.id.txtNewPassword)
    EditText txtNewPassword;
    @BindView(R.id.txtPassword)
    EditText txtPassword;

    String OTP;
    ResetPresenter presenter;
    String phoneAuthverificationId="";
     public static PhoneAuthProvider.ForceResendingToken mResendToken;
    private FirebaseAuth mAuth;

    @Override
    public int getLayoutId() {
        return R.layout.activity_reset;
    }

    @Override
    public void initView() {
        ButterKnife.bind(this);
        presenter = new ResetPresenter();
        presenter.attachView(this);


        if(!SharedHelper.getKey(this,"requestMode").isEmpty() && SharedHelper.getKey(this,"requestMode").equalsIgnoreCase("phone")){
            String phoneNo =SharedHelper.getKey(this,"phoneNo");
            mAuth = FirebaseAuth.getInstance();
            showLoading();
            if(EmailActivity.mResendToken!=null)
                resendVerificationCode("+91" + phoneNo,EmailActivity.mResendToken);
            else
                sendVerificationCode("+91" + phoneNo);
        }else {
            OTP = SharedHelper.getKey(this, Constants.SharedPref.OTP);
            //Toast.makeText(this, OTP + "otp here", Toast.LENGTH_SHORT).show();
        }
    }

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
            txtOTP.requestFocus();
            phoneAuthverificationId = s;
            mResendToken=forceResendingToken;
            EmailActivity.phoneAuthverificationId=s;
            EmailActivity.mResendToken=forceResendingToken;
        }

    };

    @OnClick({R.id.back, R.id.btnDone})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.back:

                onBackPressed();
                break;
            case R.id.btnDone:
                if(!(SharedHelper.getKey(this,"requestMode").isEmpty()) && SharedHelper.getKey(this,"requestMode").equalsIgnoreCase("phone")){
                    if (txtOTP.getText().toString().isEmpty()) {
                        txtOTP.setError("Please Enter OTP");
                        txtOTP.requestFocus();
                        return;
                    }else if (txtOTP.getText().toString().length() !=6) {
                        txtOTP.setError("OTP must be six digits long");
                        txtOTP.requestFocus();
                        return ;
                    } else if (txtPassword.getText().toString().isEmpty()) {
                        txtPassword.setError(getString(R.string.invalid_old_password));
                        txtPassword.requestFocus();
                        return;
                        //  Toasty.error(this, getString(R.string.invalid_old_password), Toast.LENGTH_SHORT, true).show();
                    } else if (txtNewPassword.getText().toString().isEmpty()) {
                        txtNewPassword.setError(getString(R.string.invalid_new_password));
                        txtNewPassword.requestFocus();
                        return;
                        // Toasty.error(this, getString(R.string.invalid_new_password), Toast.LENGTH_SHORT, true).show();
                    } else if (!txtPassword.getText().toString().equals(txtNewPassword.getText().toString())) {
                        Toasty.error(this, getString(R.string.password_should_be_same), Toast.LENGTH_SHORT, true).show();
                    } else {
                        verifyOTPOnPhone();
                    }
                    break;
                }else {
                    if (txtOTP.getText().toString().isEmpty()) {
                        txtOTP.setError("Please enter OTP");
                        txtOTP.requestFocus();
                        return;
                        // Toasty.error(this, getString(R.string.please_correct_otp), Toast.LENGTH_SHORT, true).show();
                    } else if (txtOTP.getText().toString().length()!=6) {
                        txtOTP.setError("OTP must be six digits long");
                        txtOTP.requestFocus();
                        return;
                        // Toasty.error(this, getString(R.string.please_correct_otp), Toast.LENGTH_SHORT, true).show();
                    } else if (txtPassword.getText().toString().isEmpty()) {
                        txtPassword.setError(getString(R.string.invalid_old_password));
                        txtPassword.requestFocus();
                        return;
                        //  Toasty.error(this, getString(R.string.invalid_old_password), Toast.LENGTH_SHORT, true).show();
                    } else if (txtNewPassword.getText().toString().isEmpty()) {
                        txtNewPassword.setError(getString(R.string.invalid_new_password));
                        txtNewPassword.requestFocus();
                        return;
                        // Toasty.error(this, getString(R.string.invalid_new_password), Toast.LENGTH_SHORT, true).show();
                    } else if (!txtPassword.getText().toString().equals(txtNewPassword.getText().toString())) {
                        Toasty.error(this, getString(R.string.password_should_be_same), Toast.LENGTH_SHORT, true).show();
                    } else {
                        showLoading();
                        HashMap<String, Object> map = new HashMap<>();
                        map.put("id", SharedHelper.getKey(this, "id"));
                        map.put("password", txtNewPassword.getText().toString());
                        map.put("password_confirmation", txtNewPassword.getText().toString());
                        map.put("otp",txtOTP.getText().toString());
                        map.put("request_method","email");
                        presenter.reset(map);
                    }
                    break;
                }
        }
    }


    private void verifyOTPOnPhone() {
        verifyCode(phoneAuthverificationId,txtOTP.getText().toString().trim());
    }
    private void verifyCode(String code,String otp) {
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(code, otp);
        signInWithCredential(credential);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            showLoading();
                            HashMap<String, Object> map = new HashMap<>();
                            map.put("id", SharedHelper.getKey(ResetActivity.this, "id"));
                            map.put("password", txtNewPassword.getText().toString());
                            map.put("password_confirmation", txtNewPassword.getText().toString());
                            map.put("request_method","phone");
                            presenter.reset(map);
                        } else {
                            hideLoading();
                            Toasty.error(getApplicationContext(), "You entered wrong OTP!", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    @Override
    public void onSuccess(Object object) {
        hideLoading();
        Toasty.success(this, getString(R.string.password_updated), Toast.LENGTH_SHORT, true).show();
        //SharedHelper.putKey(ResetActivity.this,"requestMode","");
        //SharedHelper.putKey(ResetActivity.this,"phoneNo","");
        //Intent goToLogin = new Intent(getApplicationContext(), EmailActivity.class);
        //goToLogin.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        //startActivity(goToLogin);
        finishAffinity();
        onBackPressed();
    }

    @Override
    public void onError(Throwable e) {
        hideLoading();
        if(e!= null)
        onErrorBase(e);
    }

    @Override
    public void onBackPressed() {
        //super.onBackPressed();
        EmailActivity.isResendActive=true;
        startActivity(new Intent(ResetActivity.this,EmailActivity.class));
        super.onBackPressed();
    }
}
