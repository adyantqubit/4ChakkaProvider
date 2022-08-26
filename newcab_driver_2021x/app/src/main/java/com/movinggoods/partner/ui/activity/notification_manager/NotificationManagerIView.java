package com.movinggoods.partner.ui.activity.notification_manager;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.NotificationManager;
import com.movinggoods.partner.data.network.model.TripResponse;

import java.util.List;

public interface NotificationManagerIView extends MvpView {

    void onSuccess(List<NotificationManager> managers);

    void onError(Throwable e);
    void onSuccess(TripResponse tripResponse);

}