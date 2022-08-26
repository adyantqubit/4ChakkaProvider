package com.movinggoods.partner.ui.activity.notification_manager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.movinggoods.partner.MvpApplication;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.fcm.MyFireBaseMessagingService;
import com.movinggoods.partner.data.network.model.NotificationManager;
import com.movinggoods.partner.data.network.model.Request_;
import com.movinggoods.partner.data.network.model.TripResponse;
import com.movinggoods.partner.ui.activity.main.MainActivity;
import com.movinggoods.partner.ui.adapter.NotificationAdapter;

import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class NotificationManagerActivity extends BaseActivity implements NotificationManagerIView {

    @BindView(R.id.rvNotificationManager)
    RecyclerView rvNotificationManager;

    private NotificationManagerPresenter<NotificationManagerActivity> presenter = new NotificationManagerPresenter<>();

    @Override
    public int getLayoutId() {
        return R.layout.activity_notification_manager;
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
        setTitle(getString(R.string.notification_manager));
        registerReceiver(myReceiver, new IntentFilter(MyFireBaseMessagingService.INTENT_FILTER));

        presenter.getNotificationManager();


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
    public void onSuccess(List<NotificationManager> managers) {
        rvNotificationManager.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        rvNotificationManager.setAdapter(new NotificationAdapter(managers));
    }

    @Override
    public void onError(Throwable e) {
        hideLoading();
        if (e != null)
            onErrorBase(e);
    }
}
