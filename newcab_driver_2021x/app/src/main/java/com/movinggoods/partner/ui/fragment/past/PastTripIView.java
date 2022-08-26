package com.movinggoods.partner.ui.fragment.past;


import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.HistoryList;

import java.util.List;

public interface PastTripIView extends MvpView {

    void onSuccess(List<HistoryList> historyList);
    void onError(Throwable e);
}
