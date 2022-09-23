package com.movinggoods.partner.ui.activity.document;

//added by- ashish
//end of code addition
import android.app.AlertDialog;
        import android.content.Context;
import android.content.Intent;
        import android.content.pm.PackageManager;
import android.net.Uri;
//added by- ashish
//end of code addition
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
        import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.movinggoods.partner.BuildConfig;
        import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.SharedHelper;
import com.movinggoods.partner.common.Utilities;
        import com.movinggoods.partner.data.network.model.Document;
import com.movinggoods.partner.data.network.model.DriverDocumentResponse;
/**
 * Added by- Ashish
*/
        import com.movinggoods.partner.data.network.model.ProviderDocuments;
/**
* End of code addition
*/
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import es.dmoral.toasty.Toasty;
import id.zelory.compressor.Compressor;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import pl.aprilapps.easyphotopicker.DefaultCallback;
import pl.aprilapps.easyphotopicker.EasyImage;
import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.EasyPermissions;

import static com.movinggoods.partner.common.Constants.MULTIPLE_PERMISSION;
import static com.movinggoods.partner.common.Constants.RC_MULTIPLE_PERMISSION_CODE;

public class DocumentActivity extends BaseActivity implements DocumentIView, EasyPermissions.PermissionCallbacks {

    public static final int ASK_MULTIPLE_PERMISSION_REQUEST_CODE = 123;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.rvDocuments)
    RecyclerView rvDocuments;
    @BindView(R.id.tvNoDocument)
    TextView tvNoDocument;
    private DocumentPresenter presenter = new DocumentPresenter();
    private List<Document> documents;
    private DocumentAdapter mAdapter;
    private boolean isFromSettings = false;
    private int adapterPos;
    private String setting;
    /**
     * Added by- Ashish on 09-06-2022
     * Reason- for documents upload validation check.
     */
    Button btnProceed;
    Button btnBack;
    private boolean canHitApi = false;

    @Override
    public int getLayoutId() {
        return R.layout.activity_document;
    }



    @Override
    public void initView() {
        ButterKnife.bind(this);
        presenter.attachView(this);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(getString(R.string.walletTransactions));
        try {
            setting = getIntent().getStringExtra("setting");
            isFromSettings = getIntent().getExtras().getBoolean("isFromSettings");
        } catch (Exception e) {
            e.printStackTrace();
            isFromSettings = false;
        }
        documents = new ArrayList<>();
        showLoading();
        /**
        * Added by Ashish
        * Reason- code to add back button functionality for document page
        */

        btnBack=findViewById(R.id.btBack);
        btnProceed=findViewById(R.id.btProceed);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                    onBackPressed();
            }
        });
		/**
		* End of code addition
		*/
        presenter.getDocuments();




    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                if (setting != null && !setting.equalsIgnoreCase("") &&
                        setting.equalsIgnoreCase("isClick")) {
                    onBackPressed();
                } else {
                    showPopUp();
                }
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    public void showPopUp() {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(DocumentActivity.this,R.style.AlertDialogCustom);

        alertDialogBuilder
                .setMessage(getString(R.string.log_out_title))
                .setCancelable(false)
                .setPositiveButton(getString(R.string.ok), (dialog, id) -> {
                    HashMap<String, Object> map = new HashMap<>();
                    map.put("id", SharedHelper.getKey(activity(),
                            Constants.SharedPref.USER_ID) + "");
                    map.put("id", SharedHelper.getKey(activity(),
                            Constants.SharedPref.USER_ID) + "");
                    presenter.logout(map);
                }).setNegativeButton(getString(R.string.cancel), (dialog, id) -> {
            String user_id = SharedHelper.getKey(activity(), Constants.SharedPref.USER_ID);
            Utilities.printV("USER_ID===>", user_id);
        //    Utilities.printV("TOKEN===>", SharedHelper.getKey(MvpApplication.getInstance(),
            dialog.cancel();
        });

        // create alert dialog
        AlertDialog alertDialog = alertDialogBuilder.create();

        // show it
        alertDialog.show();
    }


    @OnClick(R.id.btProceed)
    public void onViewClicked() {
        showLoading();
/**       Commented by- Ashish on 09-06-2022
 *        Reason- This code was not working accordingly.
 *        Desc- If user does not upload all required docs and click on submit, then only selected documents got uploaded.
 *              instead of telling him to upload all docs.
 */
//        boolean canHitApi = false;
//        for (Document document : documents)
//            if (!TextUtils.isEmpty(document.getIdVal()) || document.getImgFile() != null)
//                canHitApi = true;
/**       Added by- Ashish on 09-06-2022
 *
 */

/**
 * Added by Ashish on 18-08-2022
 * Reason - If admin add a new document then user will get a screen where he must add new document.
 *          user adds on new document then clicks of proceed button then gets an error telling him to upload all documents
 *          This code will check if some documents are already uploaded then set those documents in ui
 */
        for( Document document :documents){
            ProviderDocuments providerDocuments=document.getProviderDocuments();
            if(providerDocuments!=null){
                String docId=providerDocuments.getDocumentId();
                String url=providerDocuments.getUrl();
                if(url!=null){
                    document.setIdVal(docId);
                    document.setImgUri(Uri.parse(url));
                    if(document.getImgFile()==null){
                        try{
                            File f=new File(url);
                            document.setImgFile(f);
                        }catch (Exception e){
                            System.out.println(e.getMessage());
                        }
                    }
                }
            }
        }
/**
 * End of code addition
 */
        for (Document document : documents) {

            if (!TextUtils.isEmpty(document.getIdVal()) && document.getImgFile() != null) {
                canHitApi = true;
            }else{
                canHitApi = false;
                break;
            }
        }

//        for (Document document : documents) {
//
//            if (!TextUtils.isEmpty(document.getIdVal()) && document.getImgFile() != null) {
//                canHitApi = true;
//            }else{
//                canHitApi = false;
//                break;
//            }
//        }
/**
* End of code addition
*/        
        if (canHitApi) {
            /**
             * Added by Ashish on 18-08-2022
             * Reason - To unset the data of alrady uploaded documents so that they will not be replaced
             */
            for( Document document :documents) {
                ProviderDocuments providerDocuments = document.getProviderDocuments();
                if (providerDocuments != null) {
                    document.setIdVal(null);
                    document.setImgUri(null);
                    document.setImgFile(null);
                }
            }
            /**
             * End of code addition
             */
            Map<String, RequestBody> params = new HashMap<>();
            List<MultipartBody.Part> file = new ArrayList<>();
            for (int i = 0; i < documents.size(); i++)
                if (documents.get(i).getImgFile() != null) {
                    params.put("id[" + params.size() + "]", toRequestBody(String.valueOf(documents.get(i).getId())));
                    file.add(MultipartBody.Part.createFormData("document[" + file.size() + "]", documents.get(i).getImgFile().getName(),
                            RequestBody.create(MediaType.parse("image/*"), documents.get(i).getImgFile())));
                }
            presenter.postUploadDocuments(params, file);
        } else {
            hideLoading();
            /**
             * Commented and modified by Ashish dewanga on 23-09-2022
             * Issue No- Chakka-69
             * Reason- To add different messages for different no of documents
             */
//            Toasty.error(this, getString(R.string.add_all_documents), Toast.LENGTH_SHORT, true).show();
            int count=0;
            for (Document document : documents) {
                if (TextUtils.isEmpty(document.getIdVal()) && document.getImgFile() == null) {
                    count++;
                }
            }
            if(count>1)
                Toasty.error(this, getString(R.string.add_all_documents), Toast.LENGTH_SHORT, true).show();
            else
                Toasty.error(this, getString(R.string.add_one_document), Toast.LENGTH_SHORT, true).show();
            /**
             * End of code modification
             */
        }
    }

    @Override
    public void onSuccess(DriverDocumentResponse response) {


        Log.d("response","::::"+response);

        documents = response.getDocuments();
        Log.d("documents","::::"+documents);
        mAdapter = new DocumentAdapter(documents);
        mAdapter.setDocuments(documents);
        if (documents.size() > 0) {
        	/**
        	* Commented by- Ashish
        	* Reason- Implemented a logic to check if documents are
        	*         are uploaded then dont show proceed button
        	*/
        	// rvDocuments.setLayoutManager(new LinearLayoutManager(activity(), LinearLayoutManager.VERTICAL, false));
            //    rvDocuments.setAdapter(mAdapter);
            //    Log.d("rvDocuments","::::"+mAdapter);
            //    tvNoDocument.setVisibility(View.INVISIBLE);
            //    rvDocuments.setVisibility(View.VISIBLE);
            /**
            * End of comment
            */
            /**
        	* Added by- Ashish
        	* Reason- Implemented a logic to check if documents are
        	*         are uploaded then dont show proceed button
        	*/    
            boolean notUploaded=false;
            for(int i=0;i<documents.size();i++){
                if(documents.get(i).getProviderDocuments()==null || documents.get(i).equals("")){
                    notUploaded=true;
                    break;
                }
            }
            if(notUploaded){
                rvDocuments.setLayoutManager(new LinearLayoutManager(activity(), LinearLayoutManager.VERTICAL, false));
                rvDocuments.setAdapter(mAdapter);
                Log.d("rvDocuments","::::"+mAdapter);
                tvNoDocument.setVisibility(View.INVISIBLE);
                rvDocuments.setVisibility(View.VISIBLE);
                btnProceed.setText("Proceed");

            }else{
                tvNoDocument.setVisibility(View.VISIBLE);
                rvDocuments.setVisibility(View.INVISIBLE);
                btnProceed.setText("Uploaded");
                btnProceed.setVisibility(View.INVISIBLE);


            }
            /**
            * End of code addition
            */
        } else {
            tvNoDocument.setVisibility(View.VISIBLE);
            rvDocuments.setVisibility(View.INVISIBLE);

        }
        hideLoading();
    }

    @Override
    public void onDocumentSuccess(DriverDocumentResponse response) {

        Log.d("response12345","::::"+response);

        if (!isFromSettings) finish();
        else {
            documents = response.getDocuments();
            mAdapter.setDocuments(documents);
         //   mAdapter.notifyDataSetChanged();
        }
        //startActivity(new Intent(getApplicationContext(), MainActivity.class));
        hideLoading();
    }

    @AfterPermissionGranted(RC_MULTIPLE_PERMISSION_CODE)
    public void MultiplePermissionTask(int pos) {
        this.adapterPos = pos;
        if (hasMultiplePermission()) pickImage();
        else EasyPermissions.requestPermissions(
                this, getString(R.string.please_accept_permission),
                RC_MULTIPLE_PERMISSION_CODE,
                MULTIPLE_PERMISSION);
    }

    private boolean hasMultiplePermission() {
        return EasyPermissions.hasPermissions(this, MULTIPLE_PERMISSION);
    }

    @Override
    public void onError(Throwable e) {
        hideLoading();
        if (e != null)
            onErrorBase(e);
    }

    @Override
    public void onSuccessLogout(Object object) {
        Utilities.LogoutApp(activity(), "");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            EasyImage.handleActivityResult(requestCode, resultCode, data, DocumentActivity.this, new DefaultCallback() {
                @Override
                public void onImagesPicked(@NonNull List<File> imageFiles, EasyImage.ImageSource source, int type) {
                    setImageToView(imageFiles.get(0));
                }
            });
        } catch (Exception e) {
            Toasty.error(this, getString(R.string.invalid_img_file), Toast.LENGTH_SHORT, true).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (permissions.length == 0) return;
        boolean allPermissionsGranted = true;
        if (grantResults.length > 0) for (int grantResult : grantResults)
            if (grantResult != PackageManager.PERMISSION_GRANTED) {
                allPermissionsGranted = false;
                break;
            }
        if (!allPermissionsGranted) {
            boolean somePermissionsForeverDenied = false;
            for (String permission : permissions) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                    //denied
                    Log.e("denied", permission);
                } else {
                    if (ActivityCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                        //allowed
                        Log.e("allowed", permission);
                    } else {
                        //set to never ask again
                        Log.e("set to never ask again", permission);
                        somePermissionsForeverDenied = true;
                    }
                }
            }
            if (somePermissionsForeverDenied) {
                final AlertDialog.Builder builder = new AlertDialog.Builder(this,R.style.AlertDialogCustom);
                builder
                        .setTitle("Required permission")
                        .setMessage("You have not accepted some of the required permissions for this app. " +
                                "Please open settings, go to permission and allow it.")
                        .setPositiveButton("Configure", (dialog, which) -> {
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", getPackageName(), null));
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> {
                        })
                        .setCancelable(false)
                        .create()
                        .show();
            }
        } else {
            switch (requestCode) {
                case ASK_MULTIPLE_PERMISSION_REQUEST_CODE:
                    if (grantResults.length > 0) {
                        boolean permission1 = grantResults[1] == PackageManager.PERMISSION_GRANTED;
                        boolean permission2 = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                        if (permission1 && permission2) pickImage();

                        else
                            Toast.makeText(getApplicationContext(), "Please give permission", Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        }
    }

    private void setImageToView(@NonNull File file) {
        try {
            File compressedImageFile = new Compressor(this).compressToFile(file);
            documents.get(adapterPos).setImgFile(compressedImageFile);
            mAdapter.setDocuments(documents);
            documents.get(adapterPos).setIdVal("id[" + adapterPos + "]");
            mAdapter.notifyItemChanged(adapterPos);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {

    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {

    }

    public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.MyViewHolder> {

        private List<Document> mDocuments;
        private Context mContext;

        DocumentAdapter(List<Document> documents) {
            this.mDocuments = documents;
        }

        void setDocuments(List<Document> mDocuments) {
            this.mDocuments = mDocuments;
        }

        @NonNull
        @Override
        public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            mContext = parent.getContext();
            return new MyViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.list_item_document, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
            holder.tvDocTitle.setText(mDocuments.get(position).getName());
            if (mDocuments.get(position).getImgFile() != null) {
                Glide.with(activity())
                        .load(Uri.fromFile(mDocuments.get(position).getImgFile()))
                        .apply(RequestOptions.placeholderOf(R.drawable.ic_document_placeholder).
                                diskCacheStrategy(DiskCacheStrategy.NONE)
                                .skipMemoryCache(true)
                                .dontAnimate().error(R.drawable.ic_document_placeholder))
                        .into(holder.ivDocument);
                holder.btAddDocument.setText(mContext.getText(R.string.edit));
            } else if (mDocuments.get(position).getProviderDocuments() != null) {
                Glide.with(activity())
                        .load(BuildConfig.BASE_IMAGE_URL + mDocuments.get(position).getProviderDocuments().getUrl())
                        .apply(RequestOptions.placeholderOf(null).diskCacheStrategy(DiskCacheStrategy.NONE)
                                .skipMemoryCache(true).dontAnimate())
                        .into(holder.ivDocument);
                holder.btAddDocument.setText(mContext.getText(R.string.edit));
            }
        }

        @Override
        public int getItemCount() {
            return mDocuments.size();
        }

        @Override
        public int getItemViewType(int position) {
            return position;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.tvDocTitle)
            TextView tvDocTitle;
            @BindView(R.id.ivDocument)
            ImageView ivDocument;
            @BindView(R.id.btAddDocument)
            Button btAddDocument;

            MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, itemView);
            }

            @OnClick(R.id.btAddDocument)
            public void onViewClicked() {
                MultiplePermissionTask(getAdapterPosition());
            }
        }
    }


}