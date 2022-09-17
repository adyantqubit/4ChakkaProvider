package com.movinggoods.partner.ui.activity.email;

import android.content.Intent;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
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

import java.util.HashMap;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import es.dmoral.toasty.Toasty;

public class EmailActivity extends BaseActivity implements EmailIView {

    @BindView(R.id.email)
    EditText email;
    @BindView(R.id.sign_up)
    TextView signUp;
    @BindView(R.id.next)
    FloatingActionButton next;
    @BindView(R.id.pass)
    EditText pass;
    String num="";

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
        findViewById(R.id.imageView2).setOnClickListener(view -> {
            /**
             * Added by Manisha Date-12/09/2022
             * Reason - To show proper error message on phone icon or email icon selected and text field is empty
             */
            if(email.getError()!=null && !email.getError().toString().isEmpty()){
                email.setError(null);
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
             * Added by Manisha Date-12/09/2022
             * Reason - To show proper error message on phone icon or email icon selected and text field is empty
             */
            if(email.getError()!=null && !email.getError().toString().isEmpty()){
                email.setError(null);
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


         findViewById(R.id.toolbar).setOnClickListener(view->{
             onBackPressed();
         });

/*        if (BuildConfig.DEBUG) {
            email.setText("partner@dragon.com");
            pass.setText("password");
        }*/
    }

    @OnClick({ R.id.sign_up, R.id.next,R.id.forgot_password})
    public void onViewClicked(View view) {
        switch (view.getId()) {



            case R.id.forgot_password:

                if (email.getText().toString().isEmpty()) {
                    email.setError("Please enter valid email");
                    email.requestFocus();
                    return;
                }
                    showLoading();
                    String Email01= email.getText().toString();
                    presenter.forgotPassword1(Email01);

                break;
            case R.id.sign_up:
                startActivity(new Intent(this, RegisterActivity.class));
                break;
            case R.id.next:
//                if (email.getText().toString().isEmpty()) {
//                    Toasty.error(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT, true).show();
//                    return;
//                }
//                Intent i = new Intent(this, PasswordActivity.class);
//                i.putExtra(Constants.SharedPref.EMAIL, email.getText().toString());
//                SharedHelper.putKey(this, Constants.SharedPref.TXT_EMAIL, email.getText().toString());
//                startActivity(i);
                login();
               // break;
        }
    }
    private void login() {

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
            // Toasty.error(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT, true).show();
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
            // Toasty.error(this, getString(R.string.invalid_password), Toast.LENGTH_SHORT, true).show();
            return;
        }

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
           startActivity(new Intent(this, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
           finish();
       }

    }

    @Override
    public void onSuccess(ForgotResponse forgotResponse) {
        hideLoading();
        Toasty.success(this, forgotResponse.getMessage(), Toast.LENGTH_SHORT, true).show();


        SharedHelper.putKey(this, Constants.SharedPref.TXT_EMAIL, email.getText().toString());
        SharedHelper.putKey(this, Constants.SharedPref.OTP, String.valueOf(forgotResponse.getProvider().getOtp()));
        SharedHelper.putKey(this, Constants.SharedPref.ID, String.valueOf(forgotResponse.getProvider().getId()));
        startActivity(new Intent(this, ResetActivity.class));
    }

    @Override
    public void onSuccess(ForgotResponse1 object1) {

        hideLoading();
        Toasty.success(this, object1.getMessage(), Toast.LENGTH_SHORT, true).show();


        SharedHelper.putKey(this, Constants.SharedPref.TXT_EMAIL, email.getText().toString());
        SharedHelper.putKey(this, Constants.SharedPref.OTP, String.valueOf(object1.getProvider().getOtp()));
        SharedHelper.putKey(this, Constants.SharedPref.ID, String.valueOf(object1.getProvider().getId()));
        startActivity(new Intent(this, ResetActivity.class));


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
}
