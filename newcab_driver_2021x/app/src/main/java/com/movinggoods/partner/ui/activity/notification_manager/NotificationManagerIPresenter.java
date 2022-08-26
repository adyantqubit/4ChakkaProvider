package com.movinggoods.partner.ui.activity.notification_manager;

import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface NotificationManagerIPresenter<V extends NotificationManagerIView> extends MvpPresenter<V> {
    void getNotificationManager();
    void getTrip(HashMap<String, Object> params);

}
