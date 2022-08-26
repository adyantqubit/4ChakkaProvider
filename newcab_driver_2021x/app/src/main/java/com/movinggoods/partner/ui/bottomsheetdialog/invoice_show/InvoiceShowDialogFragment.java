package com.movinggoods.partner.ui.bottomsheetdialog.invoice_show;

import android.annotation.SuppressLint;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.movinggoods.partner.MvpApplication;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseBottomSheetDialogFragment;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.data.network.model.Payment;
import com.movinggoods.partner.data.network.model.ServiceType;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;

import static com.movinggoods.partner.MvpApplication.DATUM_history_detail;

public class InvoiceShowDialogFragment extends BaseBottomSheetDialogFragment {

    Unbinder unbinder;

    @BindView(R.id.btnClose)
    Button btnClose;
    @BindView(R.id.lblBookingid)
    TextView lblBookingid;
    @BindView(R.id.lblDistanceTravelled)
    TextView lblDistanceTravelled;
    @BindView(R.id.lblTimetaken)
    TextView lblTimetaken;
    @BindView(R.id.lblBasreFare)
    TextView lblBasreFare;
    @BindView(R.id.lblDistanceFare)
    TextView lblDistanceFare;
    @BindView(R.id.lblTax)
    TextView lblTax;
    @BindView(R.id.lblTips)
    TextView lblTips;
    @BindView(R.id.lblTotal)
    TextView lblTotal;
    @BindView(R.id.distance_container)
    LinearLayout distanceContainer;
    @BindView(R.id.lblTimeFare)
    TextView lblTimeFare;
    @BindView(R.id.time_container)
    LinearLayout timeContainer;
    @BindView(R.id.tips_layout)
    LinearLayout tipsLayout;
    @BindView(R.id.llAmountToBePaid)
    LinearLayout llAmountToBePaid;
    @BindView(R.id.lblPaid)
    TextView lblPaid;

    public InvoiceShowDialogFragment() {
    }

    @Override
    public int getLayoutId() {
        return R.layout.fragment_invoice_show_dialog;
    }

    @Override
    public void initView(View view) {
        unbinder = ButterKnife.bind(this, view);
        init();
    }

    @SuppressLint("SetTextI18n")
    private void init() {
        if (DATUM_history_detail != null) {
            lblBookingid.setText(DATUM_history_detail.getBookingId());
            lblDistanceTravelled.setText(DATUM_history_detail.getDistance() + "");
            lblTimetaken.setText(DATUM_history_detail.getTravelTime() + "");

            Payment payment = DATUM_history_detail.getPayment();
            if (payment != null) {
            	//Commented and modified by- Ashish
//                lblBasreFare.setText((Constants.Currency +
//                        MvpApplication.getInstance().getNewNumberFormat(Double.parseDouble(payment.getFixed() + ""))));
                lblBasreFare.setText((Constants.Currency +
                        payment.getFixed() + ""));
                //Commented and modified by- Ashish
//                lblTax.setText((Constants.Currency +
//                        MvpApplication.getInstance().getNewNumberFormat(Double.parseDouble(payment.getTax() + ""))));
                lblTax.setText((Constants.Currency +
                        payment.getTax() + ""));
                if (payment.getTips() == 0 || payment.getTips() == 0.0)
                    tipsLayout.setVisibility(View.GONE);
                else {
                    tipsLayout.setVisibility(View.VISIBLE);
                //Commented and modified by- Ashish                    
//                    lblTips.setText((Constants.Currency +
//                            MvpApplication.getInstance().getNewNumberFormat(Double.parseDouble(payment.getTips() + ""))));
                    lblTips.setText((Constants.Currency +
                           payment.getTips() + ""));
                }
                Double pastTripTotal = payment.getTotal() + payment.getTips();
                //Commented and modified by- Ashish                
//                lblTotal.setText((Constants.Currency +
//                        MvpApplication.getInstance().getNewNumberFormat(Double.parseDouble(pastTripTotal + ""))));
                lblTotal.setText((Constants.Currency +
                       pastTripTotal + ""));


                if (payment.getPayable() > 0) {
                    llAmountToBePaid.setVisibility(View.VISIBLE);
                //Commented and modified by- Ashish                    
//                    lblPaid.setText((Constants.Currency +
//                            MvpApplication.getInstance().getNewNumberFormat(Double.parseDouble(payment.getPayable() + ""))));
                    lblPaid.setText((Constants.Currency +
                           payment.getPayable() + ""));
                } else llAmountToBePaid.setVisibility(View.GONE);

                ServiceType serviceType = DATUM_history_detail.getServiceType();
                if (serviceType != null) {
                    String serviceCalculator = serviceType.getCalculator();
                    switch (serviceCalculator) {
                        case Constants.InvoiceFare.MIN:
                            distanceContainer.setVisibility(View.GONE);
                            timeContainer.setVisibility(View.GONE);
                //Commented and modified by- Ashish                            
//                            lblTimeFare.setText(Constants.Currency +
//                                    MvpApplication.getInstance().getNewNumberFormat(payment.getMinute()));
                            lblTimeFare.setText(Constants.Currency +
                                    payment.getMinute());
                            break;
                        case Constants.InvoiceFare.HOUR:
                            distanceContainer.setVisibility(View.GONE);
                            timeContainer.setVisibility(View.GONE);
                //Commented and modified by- Ashish                            
//                            lblTimeFare.setText(Constants.Currency +
//                                    MvpApplication.getInstance().getNewNumberFormat(payment.getHour()));
                            lblTimeFare.setText(Constants.Currency +
                                   payment.getHour());
                            break;
                        case Constants.InvoiceFare.DISTANCE:
                            distanceContainer.setVisibility(View.GONE);
                            timeContainer.setVisibility(View.GONE);
                //Commented and modified by- Ashish                            
//                            lblDistanceFare.setText(Constants.Currency +
//                                    MvpApplication.getInstance().getNewNumberFormat(payment.getDistance()));
                            lblDistanceFare.setText(Constants.Currency +
                                   payment.getDistance());
                            break;
                        case Constants.InvoiceFare.DISTANCEMIN:
                            distanceContainer.setVisibility(View.GONE);
                            timeContainer.setVisibility(View.GONE);
                //Commented and modified by- Ashish                            
//                            lblTimeFare.setText(Constants.Currency +
//                                    MvpApplication.getInstance().getNewNumberFormat(payment.getMinute()));
//                            lblDistanceFare.setText(Constants.Currency +
//                                    MvpApplication.getInstance().getNewNumberFormat(payment.getDistance()));
                            lblTimeFare.setText(Constants.Currency +
                                   payment.getMinute());
                            lblDistanceFare.setText(Constants.Currency +
                                    payment.getDistance());
                            break;
                        case Constants.InvoiceFare.DISTANCEHOUR:
                            distanceContainer.setVisibility(View.GONE);
                            timeContainer.setVisibility(View.GONE);
                 //Commented and modified by- Ashish
//                            lblTimeFare.setText(Constants.Currency +
//                                    MvpApplication.getInstance().getNewNumberFormat(payment.getHour()));
//                            lblDistanceFare.setText(Constants.Currency +
//                                    MvpApplication.getInstance().getNewNumberFormat(payment.getDistance()));
                            lblTimeFare.setText(Constants.Currency +
                                   payment.getHour());
                            lblDistanceFare.setText(Constants.Currency +
                                   payment.getDistance());
                            break;
                        default:
                            break;
                    }
                }
                //Commented and modified by- Ashish                
//                lblDistanceFare.setText((Constants.Currency +
//                        MvpApplication.getInstance().getNewNumberFormat(Double.parseDouble(payment.getDistance() + ""))));
                lblDistanceFare.setText((Constants.Currency +
                       payment.getDistance() + ""));
            }
        }
    }

    @OnClick(R.id.btnClose)
    public void onViewClicked() {
        dismissAllowingStateLoss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
