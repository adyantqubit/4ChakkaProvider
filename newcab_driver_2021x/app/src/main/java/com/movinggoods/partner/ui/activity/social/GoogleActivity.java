package com.movinggoods.partner.ui.activity.social;
/**
 * Created by- Ashish on 16-09-2022
 * Issue No- 4CH-E02
 * Reason- implementing google oauth on driver apk
 */
import android.content.Intent;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.OnBackPressedDispatcher;
import androidx.annotation.NonNull;

import com.facebook.CallbackManager;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInApi;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.OptionalPendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.movinggoods.partner.BuildConfig;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.SharedHelper;
import com.movinggoods.partner.data.network.model.Token;
import com.movinggoods.partner.data.network.model.User;
import com.movinggoods.partner.ui.activity.email.EmailActivity;
import com.movinggoods.partner.ui.activity.main.MainActivity;

import java.util.HashMap;

import butterknife.ButterKnife;
import es.dmoral.toasty.Toasty;

public class GoogleActivity extends BaseActivity implements SocialIView  {

    private GoogleApiClient googleApiClient;
    private GoogleSignInOptions gso;
    private GoogleSignInClient mGoogleSignInClient;

    private SocialPresenter<GoogleActivity> presenter = new SocialPresenter<>();

    private static final int RC_SIGN_IN = 1;
    private HashMap<String, Object> map = new HashMap<>();
    private String mobile=null;

    @Override
    public int getLayoutId() {
        return R.layout.activity_google;
    }

    @Override
    public void onBackPressed() {

        try{
            hideLoading();
        }catch(Exception e){

        }
        super.onBackPressed();
        startActivity(new Intent(GoogleActivity.this,EmailActivity.class));
        finish();
    }

    @Override
    public void initView() {
        ButterKnife.bind(this);
        presenter.attachView(this);
        mobile=getIntent().getStringExtra("mobile");

        deviceToken = SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_TOKEN);
        deviceId = SharedHelper.getKeyFCM(this, Constants.SharedPref.DEVICE_ID);
//
//        if (TextUtils.isEmpty(deviceToken))
//            FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(this, new OnSuccessListener<InstanceIdResult>() {
//                @Override
//                public void onSuccess(InstanceIdResult instanceIdResult) {
//                    deviceToken = instanceIdResult.getToken();
//                    SharedHelper.putKeyFCM(GoogleActivity.this, Constants.SharedPref.DEVICE_TOKEN, deviceToken);
//                }
//            });
//
//        if (TextUtils.isEmpty(deviceId)) {
//            deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
//            SharedHelper.putKeyFCM(this, Constants.SharedPref.DEVICE_ID, deviceId);
//        }

        map.put("device_id", deviceId);
        map.put("device_type", BuildConfig.DEVICE_TYPE);
        map.put("device_token", deviceToken);

        gso =  new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        mGoogleSignInClient.signOut()
                .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        // ...
                    }
                });
        signIn();


    }

    private void signIn() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleSignInResult(task);
        }
    }

    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        if(!completedTask.isSuccessful()){
            hideLoading();
            Toasty.info(getApplicationContext(),"Login cancelled",Toast.LENGTH_LONG).show();
            startActivity(new Intent(GoogleActivity.this,EmailActivity.class));
            finish();
        }else {
            try {
                GoogleSignInAccount account = completedTask.getResult(ApiException.class);
                String userEmail = account.getEmail();
                String userName = account.getDisplayName();
                String userId = account.getId();
                String code = account.getServerAuthCode();
                String Account = String.valueOf(account.getAccount());

                String[] arr = userName.split(" ");
                /**
                 * modified by ashish on 08-09-2022
                 * Reason- to split fullname to first name and half name
                 */
                String fname = " ";
                String lname = "_";
                if (arr.length > 1) {
                    fname = arr[0];
                    lname = arr[1];
                } else if (arr.length == 1) {
                    fname = arr[0];
                }
                /**
                 * End of code modification
                 */
                map.put("username", userEmail);
                map.put("first_name", fname);
                map.put("last_name", lname);
                map.put("social_unique_id", "1234566");
                map.put("gender", "Male");
                map.put("login_by", "google");

                presenter.checkEmailExists(userEmail);

            } catch (ApiException e) {
                // The ApiException status code indicates the detailed failure reason.
                // Please refer to the GoogleSignInStatusCodes class reference for more information.
            }
        }
    }

    private void gotoMainActivity(){
        Intent intent=new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public void onSuccess(User user) {

        if(user.getBlock()==1){
            hideLoading();
            Toasty.error(activity(),"Your account is blocked,please contact to adminstrations",Toast.LENGTH_SHORT).show();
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
//        try {
//            hideLoading();
//        } catch (Exception e1) {
//            e1.printStackTrace();
//        }
//        String accessToken = "Bearer " +
//                token.getAccessToken();
//        SharedHelper.putKey(this, "access_token", accessToken);
//        //SharedHelper.putKey(this, "refresh_token", token.getRefreshToken());
//        SharedHelper.putKey(this, "logged_in", true);
//        finishAffinity();
//
//        startActivity(new Intent(this, MainActivity.class));

//        Auth.GoogleSignInApi.signOut(googleApiClient).setResultCallback(
//                new ResultCallback<Status>() {
//                    @Override
//                    public void onResult(Status status) {
//                        if (status.isSuccess()){
//                            gotoMainActivity();
//                        }else{
//                            Toast.makeText(getApplicationContext(),"Session not close",Toast.LENGTH_LONG).show();
//                        }
//                    }
//                });
   //     finish();
    }

    @Override
    public void onEmailSuccess(JsonObject msg) {
        hideLoading();
        if(msg.has("exists")){
            JsonElement json = msg.get("exists");
            String exists = json.getAsString();

            if(exists.equalsIgnoreCase("yes")) {

                presenter.socialsignin(map);
            }
            else{

                Toasty.info(getApplicationContext(),"Your Email is not registered. Please register first!").show();
                startActivity(new Intent(GoogleActivity.this,EmailActivity.class));
                finish();
            }
        }
    }

    @Override
    public void onError(Throwable e) {
        try{
            hideLoading();

        }catch (Exception e1){

        }
        //startActivity(new Intent(GoogleActivity.this,EmailActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        //presenter.onDetach();
        super.onDestroy();
        //startActivity(new Intent(GoogleActivity.this,EmailActivity.class));
        finish();

    }


}