package com.movinggoods.partner.ui.activity.earnings;


import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.EarningsList;
import com.movinggoods.partner.data.network.model.TripResponse;

public interface EarningsIView extends MvpView {

    void onSuccess(EarningsList earningsLists);

    void onError(Throwable e);
    void onSuccess(TripResponse tripResponse);

}
