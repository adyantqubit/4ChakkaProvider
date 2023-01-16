package com.movinggoods.partner.ui.activity.wallet;

import android.accounts.Account;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.method.DigitsKeyListener;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
/**
 * Added by Ashish on 25-09-2022
 * Issue No - Chakka-92
 * Reason - Payment gateway integration
 */
//import com.cashfree.pg.api.CFPaymentGatewayService;
//import com.cashfree.pg.core.api.CFSession;
//import com.cashfree.pg.core.api.CFTheme;
//import com.cashfree.pg.core.api.callback.CFCheckoutResponseCallback;
//import com.cashfree.pg.core.api.utils.CFErrorResponse;
//import com.cashfree.pg.ui.api.CFDropCheckoutPayment;
//import com.cashfree.pg.ui.api.CFPaymentComponent;
/**
 * End of code addition
 */
import com.cashfree.pg.api.CFPaymentGatewayService;
import com.cashfree.pg.core.api.CFSession;
import com.cashfree.pg.core.api.CFTheme;
import com.cashfree.pg.core.api.callback.CFCheckoutResponseCallback;
import com.cashfree.pg.core.api.utils.CFErrorResponse;
import com.cashfree.pg.ui.api.CFDropCheckoutPayment;
import com.cashfree.pg.ui.api.CFPaymentComponent;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.movinggoods.partner.MvpApplication;
import com.movinggoods.partner.common.fcm.MyFireBaseMessagingService;
import com.movinggoods.partner.data.network.model.Request_;
import com.movinggoods.partner.data.network.model.TripResponse;
import com.movinggoods.partner.data.network.model.WalletTransation;
/**
* End of code addition
*/
import com.movinggoods.partner.ui.activity.account.AccountActivity;
import com.movinggoods.partner.ui.activity.main.MainActivity;
import com.razorpay.Checkout;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.SharedHelper;
import com.movinggoods.partner.data.network.model.WalletMoneyAddedResponse;
import com.movinggoods.partner.data.network.model.WalletResponse;
import com.movinggoods.partner.ui.activity.payment.PaymentActivity;
import com.movinggoods.partner.ui.activity.request_money.RequestMoneyActivity;
import com.movinggoods.partner.ui.adapter.WalletAdapter;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import es.dmoral.toasty.Toasty;

import static com.movinggoods.partner.ui.activity.payment.PaymentActivity.PICK_PAYMENT_METHOD;

/**
 * Commented by Ashish on 25-09-2022
 */
//public class WalletActivity extends BaseActivity implements WalletIView  {
/**
 * Added by Ashish on 25-09-2022
 * Issue No - Chakka-92
 * Reason - Payment gateway integration
 */

public class WalletActivity extends BaseActivity implements WalletIView , CFCheckoutResponseCallback {
    /**
     * End of code addition
     */

    String TAG = "WalletActivity";
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.tvWalletAmt)
    TextView tvWalletAmt;
    @BindView(R.id.rvWalletData)
    RecyclerView rvWalletData;
    @BindView(R.id.tvWalletPlaceholder)
    TextView tvWalletPlaceholder;
    @BindView(R.id.llWalletHistory)
    LinearLayout llWalletHistory;
    @BindView(R.id.ivRequestMoney)
    TextView ivRequestMoney;
    @BindView(R.id.addAmount)
    Button addAmount;
    @BindView(R.id.withdraw)
    Button withdrawAmmount;
    @BindView(R.id.etRequestAmt)
    EditText etRequestAmt;
    private WalletPresenter mPresenter = new WalletPresenter();
    private double walletAmt;

    public static Request_ DATUM = null;
    String orderID = "";
    String token = "";

    /**
     * Added by Ashish on 25-09-2022
     * Issue No - Chakka-92
     * Reason - Payment gateway integration
     */
    CFSession.Environment cfEnvironment = CFSession.Environment.SANDBOX;
    /**
     * End of code addition
     */

    private BroadcastReceiver myReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            HashMap<String, Object> params = new HashMap<>();
            if (MvpApplication.mLastKnownLocation != null) {
                params.put("latitude", MvpApplication.mLastKnownLocation.getLatitude());
                params.put("longitude", MvpApplication.mLastKnownLocation.getLongitude());
            }
            mPresenter.getTrip(params);
        }
    };

    @Override
    public int getLayoutId() {
        return R.layout.activity_wallet;
    }


    @Override
    public void initView() {
        ButterKnife.bind(this);
        /**
         * Commented on 23/09/2022
         * Issue - CHAKKA-91
         * Reason-To restrict user to input amount in decimal or in paisa
         */
        //etRequestAmt.setKeyListener(new DigitsInputFilter());
        //End of comment

        mPresenter.attachView(this);
        registerReceiver(myReceiver, new IntentFilter(MyFireBaseMessagingService.INTENT_FILTER));
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(getString(R.string.wallet));

        /**
         * Added by Ashish on 25-09-2022
         * Issue No - Chakka-92
         * Reason - Payment gateway integration
         */
        try {
            CFPaymentGatewayService.getInstance().setCheckoutCallback(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
        /**
         * End of code addition
         */

        showLoading();
        if (SharedHelper.getIntKey(this, "card") == 0 || SharedHelper.getIntKey(this, "online") == 0) ivRequestMoney.setVisibility(View.GONE);
        else ivRequestMoney.setVisibility(View.VISIBLE);
        mPresenter.getWalletData();
        rvWalletData.setLayoutManager(new LinearLayoutManager(activity(), LinearLayoutManager.VERTICAL, false));
        rvWalletData.setItemAnimator(new DefaultItemAnimator());
        rvWalletData.setHasFixedSize(true);

    }


    @Override
    public void onSuccess(TripResponse response) {

        DATUM = response.getRequests().get(0).getRequest();
        DATUM.getStatus();
        if(DATUM.getStatus().equalsIgnoreCase("Searching"))
        {
            onBackPressed();
        }
        //Toast.makeText(getApplicationContext(),"your"+DATUM.getStatus(),Toast.LENGTH_SHORT).show();

    }



    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(myReceiver);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        //unregisterReceiver(myReceiver);
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(myReceiver, new IntentFilter(MyFireBaseMessagingService.INTENT_FILTER));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @OnClick({R.id.addAmount,R.id.withdraw})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.addAmount:
                if (etRequestAmt.getText().toString().trim().isEmpty()) {
//                    Toast.makeText(activity(), getString(R.string.invalid_amount), Toast.LENGTH_SHORT).show();
                    Toasty.info(activity(), getString(R.string.invalid_amount), Toast.LENGTH_SHORT).show();
                    return;
                } else if (Float.parseFloat(etRequestAmt.getText().toString().trim()) <= 0) {
                    Toast.makeText(getApplicationContext(),
                            getResources().getString(R.string.valid_amount), Toast.LENGTH_SHORT)
                            .show();
                    return;
                } else {
                    if(SharedHelper.getIntKey(this, "online") != 0){
                        /**
                         * Commented by Ashish
                         */
                        //startPaymentRaz();
                        /**
                         * Added by Ashish on 25-09-2022
                         * Issue No - Chakka-92
                         * Reason - Payment gateway integration
                         */

                        /**Commented by Ashish date-15/01/2023
                        **Reason-To disable add amount feature on wallet*/
                        //startPaymentCashfree();
                        //End of comment

                        /**
                         * Added by Ashish date-15/01/2023
                         * Reason-To disable add amount feature on wallet
                         */
                        Toasty.info(getApplicationContext(),"Coming soon...!!!!", Toast.LENGTH_LONG).show();
                        //End of added code

                        /**
                         * End of code addition
                         */
                    }else {
                        Intent intent = new Intent(activity(), PaymentActivity.class);
                        intent.putExtra("hideCash", true);
                        startActivityForResult(intent, PICK_PAYMENT_METHOD);
                    }
                }
                break;
            case R.id.withdraw:
                startActivity(new Intent(getApplicationContext(), AccountActivity.class));
            default:
                break;
        }
    }



    public void onPaymentSuccess(String razorpayPaymentID) {
        try {
            Toast.makeText(this, "Payment Successful " , Toast.LENGTH_SHORT).show();
            addMoney2();
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentSuccess", e);
        }
    }

    private void addMoney2() {

        showLoading();
        mPresenter.addMoneyRaz(etRequestAmt.getText().toString());
    }

    public void onPaymentError(int code, String response) {
        try {
            // Commented by Manisha Date-23/09/2022
            // Toast.makeText(this, "Payment failed: " + code + " " + response, Toast.LENGTH_SHORT).show();

            /**
             * Added by Manisha Date-23/09/2022
             * Issue - CHAKKA-88
             * Reason - when user cancel the payment then a message should be displayed 'payment cancelled'
             */
            Toast.makeText(this, " " + response, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentError", e);
        }
    }

    @Override
    public void onSuccess(WalletResponse response) {
        hideLoading();
        walletAmt = response.getWalletBalance();

        tvWalletAmt.setText(Constants.Currency + walletAmt);
        if (response.getWalletTransation() != null && response.getWalletTransation().size() > 0) {
            rvWalletData.setAdapter(new WalletAdapter(response.getWalletTransation()));
            llWalletHistory.setVisibility(View.VISIBLE);
            tvWalletPlaceholder.setVisibility(View.GONE);
        } else {
            llWalletHistory.setVisibility(View.GONE);
            tvWalletPlaceholder.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onSuccess(WalletMoneyAddedResponse response) {
        showLoading();
        etRequestAmt.setText(null);
        mPresenter.getWalletData();
    }

    @Override
    public void onError(Throwable e) {
        hideLoading();
        if (e != null)
            onErrorBase(e);
    }

    @OnClick(R.id.ivRequestMoney)
    public void onViewClicked() {
        startActivity(new Intent(this, RequestMoneyActivity.class).putExtra("WalletAmt", walletAmt));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ButterKnife.bind(this);
        try {
            CFPaymentGatewayService.getInstance().setCheckoutCallback(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PAYMENT_METHOD && resultCode == Activity.RESULT_OK && data != null)
            if (data.getStringExtra("payment_mode").equals("CARD")) {
                HashMap<String, Object> map = new HashMap<>();
                String cardId = data.getStringExtra("card_id");
                map.put("amount", etRequestAmt.getText().toString());
                map.put("card_id", cardId);
                map.put("payment_mode", "CARD");
                map.put("user_type", "provider");
                showLoading();
                mPresenter.addMoney(map);
            }
    }



    public class DigitsInputFilter extends DigitsKeyListener {

        private int decimalPlaces = 2;

        DigitsInputFilter() {
            super(false, true);
        }

        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest,
                                   int dstart, int dend) {
            CharSequence out = super.filter(source, start, end, dest, dstart, dend);
            if (out != null) {
                source = out;
                start = 0;
                end = out.length();
            }

            int length = end - start;
            if (length == 0)
                return source;

            if (dend == 0 && source.toString().equals("."))
                return "";

            int destLength = dest.length();
            for (int i = 0; i < dstart; i++) {
                if (dest.charAt(i) == '.')
                    return (destLength - (i + 1) + length > decimalPlaces) ?
                            "" : new SpannableStringBuilder(source, start, end);
            }

            for (int i = start; i < end; ++i) {
                if (source.charAt(i) == '.') {
                    if ((destLength - dend) + (end - (i + 1)) > decimalPlaces)
                        return "";
                    else
                        break;
                }
            }

            return new SpannableStringBuilder(source, start, end);
        }
    }

    String name;
    String email;
    String phone;
    public void startPaymentRaz() {
        /*
          You need to pass current activity in order to let Razorpay create CheckoutActivity
         */
        final Activity activity = this;

        final Checkout co = new Checkout();

        try {
            JSONObject options = new JSONObject();

                name=Constants.userName;
                email=Constants.userEmail;
                phone=Constants.userPhone;

            options.put("name", name);
            options.put("description", "Wallet ReCharges");
            //You can omit the image option to fetch the image from dashboard
            //options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("currency", "INR");
            options.put("amount", Double.parseDouble(etRequestAmt.getText().toString())*100);

            JSONObject preFill = new JSONObject();
            preFill.put("email", email);
            preFill.put("contact",phone);

            options.put("prefill", preFill);

            co.open(activity, options);
        } catch (Exception e) {
            Toast.makeText(activity, "Error in payment: " + e.getMessage(), Toast.LENGTH_SHORT)
                    .show();
            e.printStackTrace();
        }
    }

    /**
     * Added by Ashish on 25-09-2022
     * Issue No - Chakka-92
     * Reason - Payment gateway integration
     */
    private void startPaymentCashfree() {
        mPresenter.createCashfreeOrder(etRequestAmt.getText().toString());
    }

    @Override
    public void onCreateCashfreeOrderSuccess(JsonObject obj) {
        initiateCashfreePayment(obj);
    }

    private void initiateCashfreePayment(JsonObject obj) {
        JsonElement je=obj.get("order_id");
        String order_id=je.getAsString();
        je=obj.get("order_token");
        String order_token=je.getAsString();

        try {
            CFSession cfSession = new CFSession.CFSessionBuilder()
                    .setEnvironment(cfEnvironment)
                    .setOrderToken(order_token)
                    .setOrderId(order_id)
                    .build();
            CFPaymentComponent cfPaymentComponent = new CFPaymentComponent.CFPaymentComponentBuilder()
                    // Shows only Card and UPI modes
                    .add(CFPaymentComponent.CFPaymentModes.CARD)
                    .add(CFPaymentComponent.CFPaymentModes.UPI)
                    .build();
            // Replace with your application's theme colors
            CFTheme cfTheme = new CFTheme.CFThemeBuilder()
                    .setNavigationBarBackgroundColor("#fc2678")
                    .setNavigationBarTextColor("#ffffff")
                    .setButtonBackgroundColor("#fc2678")
                    .setButtonTextColor("#ffffff")
                    .setPrimaryTextColor("#000000")
                    .setSecondaryTextColor("#000000")
                    .build();
            CFDropCheckoutPayment cfDropCheckoutPayment = new CFDropCheckoutPayment.CFDropCheckoutPaymentBuilder()
                    .setSession(cfSession)
                    //.setCFUIPaymentModes(cfPaymentComponent)
                    .setCFNativeCheckoutUITheme(cfTheme)
                    .build();
            CFPaymentGatewayService gatewayService = CFPaymentGatewayService.getInstance();
            gatewayService.doPayment(WalletActivity.this, cfDropCheckoutPayment);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void onPaymentVerify(String s) {
        try {
            Toast.makeText(this, "Payment Successful ", Toast.LENGTH_LONG).show();
            addMoneyCashfree();
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentSuccess", e);
        }
    }

    @Override
    public void onPaymentFailure(CFErrorResponse cfErrorResponse, String s) {
        try {
            Toast.makeText(this, "Payment Failed ", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentError", e);
        }
    }

    private void addMoneyCashfree() {

        showLoading();
        mPresenter.addMoneyCashfree(etRequestAmt.getText().toString());
    }

    /**
     * End of code addition
     */

//    private void startPaymentCashfree() {
//        HashMap<String, Object> order = new HashMap<>();
//        orderID=""+System.currentTimeMillis();
//        order.put("order_id",orderID);
//        order.put("order_amount",Float.parseFloat(etRequestAmt.getText().toString()));
//        order.put("order_currency","INR");
//
//        HashMap<String, Object> customer = new HashMap<>();
//        customer.put("customer_id",Constants.userName+"_"+Constants.userEmail);
//        customer.put("customer_name",Constants.userName);
//        customer.put("customer_email",Constants.userEmail);
//        customer.put("customer_phone",Constants.userPhone);
//
//        order.put("customer_details",customer);
//
//        mPresenter.createOrder(order);
//    }
//    @Override
//    public void onSuccess(Object orderResponse) {
//        try {
//            doDropCheckoutPayment();
//        } catch (CFException e) {
//            e.printStackTrace();
//        }
//    }

//    public void doDropCheckoutPayment() throws com.cashfree.pg.core.api.exception.CFException {
//        try {
//            CFSession cfSession = new CFSession.CFSessionBuilder()
//                    .setEnvironment(cfEnvironment)
//                    .setOrderToken(token)
//                    .setOrderId(orderID)
//                    .build();
//            CFPaymentComponent cfPaymentComponent = new CFPaymentComponent.CFPaymentComponentBuilder()
//                    // Shows only Card and UPI modes
//                    .add(CFPaymentComponent.CFPaymentModes.CARD)
//                    .add(CFPaymentComponent.CFPaymentModes.UPI)
//                    .build();
//            // Replace with your application's theme colors
//            CFTheme cfTheme = new CFTheme.CFThemeBuilder()
//                    .setNavigationBarBackgroundColor("#fc2678")
//                    .setNavigationBarTextColor("#ffffff")
//                    .setButtonBackgroundColor("#fc2678")
//                    .setButtonTextColor("#ffffff")
//                    .setPrimaryTextColor("#000000")
//                    .setSecondaryTextColor("#000000")
//                    .build();
//            CFDropCheckoutPayment cfDropCheckoutPayment = new CFDropCheckoutPayment.CFDropCheckoutPaymentBuilder()
//                    .setSession(cfSession)
//                    .setCFUIPaymentModes(cfPaymentComponent)
//                    .setCFNativeCheckoutUITheme(cfTheme)
//                    .build();
//            CFPaymentGatewayService gatewayService = CFPaymentGatewayService.getInstance();
//            gatewayService.doPayment(WalletActivity.this, cfDropCheckoutPayment);
//        } catch (Exception exception) {
//            exception.printStackTrace();
//        }
//    }

//    @Override
//    public void onPaymentVerify(String s) {
//        Toast.makeText(this, "Success \n"+s, Toast.LENGTH_SHORT).show();
//    }
//
//    @Override
//    public void onPaymentFailure(CFErrorResponse cfErrorResponse, String s) {
//        Toast.makeText(this, "error \n"+cfErrorResponse+"\n"+s, Toast.LENGTH_SHORT).show();
//    }

}
