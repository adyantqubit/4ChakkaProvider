package com.movinggoods.partner.ui.activity.past_detail;


import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.HistoryDetail;

public interface PastTripDetailIView extends MvpView {

    void onSuccess(HistoryDetail historyDetail);
    void onError(Throwable e);
}
