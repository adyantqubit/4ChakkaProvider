package com.movinggoods.partner.ui.fragment.status_flow;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.TimerResponse;
import com.movinggoods.partner.data.network.model.TripResponse;

public interface StatusFlowIView extends MvpView {

    void onSuccess(Object object);

    void onWaitingTimeSuccess(TimerResponse object);
    void onSuccess(TripResponse tripResponse);
    void onError(Throwable e);
}
