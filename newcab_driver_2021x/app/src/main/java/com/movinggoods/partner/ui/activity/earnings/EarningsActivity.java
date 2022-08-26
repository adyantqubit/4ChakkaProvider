package com.movinggoods.partner.ui.activity.earnings;

import android.annotation.SuppressLint;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.movinggoods.partner.MvpApplication;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.CircularProgressBar;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.Utilities;
import com.movinggoods.partner.common.fcm.MyFireBaseMessagingService;
import com.movinggoods.partner.data.network.model.EarningsList;
import com.movinggoods.partner.data.network.model.Payment;
import com.movinggoods.partner.data.network.model.Request_;
import com.movinggoods.partner.data.network.model.Ride;
import com.movinggoods.partner.data.network.model.TripResponse;
import com.movinggoods.partner.ui.activity.main.MainActivity;
import com.movinggoods.partner.ui.adapter.EarningsTripAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

import static com.movinggoods.partner.common.Utilities.animateTextView;

public class EarningsActivity extends BaseActivity implements EarningsIView {

    EarningsPresenter presenter = new EarningsPresenter();
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.earnings_bar)
    CircularProgressBar earningsBar;
    @BindView(R.id.target_txt)
    TextView targetTxt;
    @BindView(R.id.lblEarnings)
    TextView lblEarnings;
    @BindView(R.id.rides_rv)
    RecyclerView ridesRv;
    @BindView(R.id.error_image)
    ImageView errorImage;
    @BindView(R.id.errorLayout)
    RelativeLayout errorLayout;
    @BindView(R.id.progress_bar)
    ProgressBar progressBar;

    List<Ride> list = new ArrayList<>();

    @Override
    public int getLayoutId() {
        return R.layout.activity_earnings;
    }

    public static Request_ DATUM = null;



    private BroadcastReceiver myReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            HashMap<String, Object> params = new HashMap<>();
            if (MvpApplication.mLastKnownLocation != null) {
                params.put("latitude", MvpApplication.mLastKnownLocation.getLatitude());
                params.put("longitude", MvpApplication.mLastKnownLocation.getLongitude());
            }
            presenter.getTrip(params);
        }
    };


    @Override
    public void initView() {
        ButterKnife.bind(this);
        presenter.attachView(this);
        registerReceiver(myReceiver, new IntentFilter(MyFireBaseMessagingService.INTENT_FILTER));

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(getString(R.string.earnings));
        ridesRv.setLayoutManager(new LinearLayoutManager(activity(), LinearLayoutManager.VERTICAL, false));
        ridesRv.setItemAnimator(new DefaultItemAnimator());
        ridesRv.setHasFixedSize(true);
        showLoading();
        presenter.getEarnings();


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
                //do whatever
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onSuccess(EarningsList earningsLists) {

        Utilities.printV("SIZE", earningsLists.getRides().size() + "");
        hideLoading();
        list.clear();
        list.addAll(earningsLists.getRides());
        loadAdapter(earningsLists);
    }

    @Override
    public void onError(Throwable e) {
        hideLoading();
        if (e != null)
            onErrorBase(e);
    }


    @SuppressLint("SetTextI18n")
    private void loadAdapter(EarningsList earningsLists) {

        //ProgressBar Animation
        earningsBar.setProgressWithAnimation(earningsLists.getRidesCount(), 1500);
        //Animated TextView
        animateTextView(0, earningsLists.getRidesCount(), Integer.parseInt(earningsLists.getTarget()), targetTxt);
        //Set Total Amount Value
        double total_price = 0;
        double tripTotalAmt = 0;
        for (Ride ride : earningsLists.getRides()) {
            Payment payment = ride.getPayment();
            if (payment != null) {
                tripTotalAmt = payment.getProviderPay();
                // tripTotalAmt = payment.getFixed() + payment.getDistance() + payment.getTax();
                total_price += tripTotalAmt;
            }
        }

        String currency = Constants.Currency;
        /**
         * Commented by - Ashish
         * Reason- to show decimal points
         */
//        lblEarnings.setText(currency + " " + MvpApplication.getInstance().getNewNumberFormat(
//                Double.parseDouble(String.valueOf(total_price))));
        lblEarnings.setText(currency + " " + String.valueOf(total_price));

        if (list.size() > 0) {
            EarningsTripAdapter adapter = new EarningsTripAdapter(list/*, activity()*/);
            ridesRv.setAdapter(adapter);
            ridesRv.setVisibility(View.VISIBLE);
            errorLayout.setVisibility(View.GONE);
        } else {
            ridesRv.setVisibility(View.GONE);
            errorLayout.setVisibility(View.VISIBLE);
        }
    }

}
