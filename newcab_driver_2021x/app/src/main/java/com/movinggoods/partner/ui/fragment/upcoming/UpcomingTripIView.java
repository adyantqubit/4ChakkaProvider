package com.movinggoods.partner.ui.fragment.upcoming;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.HistoryList;

import java.util.List;

public interface UpcomingTripIView extends MvpView {

    void onSuccess(List<HistoryList> historyList);
    void onError(Throwable e);
}
