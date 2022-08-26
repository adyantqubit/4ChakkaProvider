package com.movinggoods.partner.ui.activity.your_trips;

import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface YourTripIPresenter<V extends YourTripIView> extends MvpPresenter<V> {
    void getTrip(HashMap<String, Object> params);
}
