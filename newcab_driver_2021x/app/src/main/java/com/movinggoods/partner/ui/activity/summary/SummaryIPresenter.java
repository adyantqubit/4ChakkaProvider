package com.movinggoods.partner.ui.activity.summary;


import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface SummaryIPresenter<V extends SummaryIView> extends MvpPresenter<V> {

    void getSummary(String data);
    void getTrip(HashMap<String, Object> params);

}
