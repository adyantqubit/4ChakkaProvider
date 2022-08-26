package com.movinggoods.partner.ui.activity.earnings;


import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface EarningsIPresenter<V extends EarningsIView> extends MvpPresenter<V> {

    void getEarnings();
    void getTrip(HashMap<String, Object> params);

}
