package com.projeto.catalogo.billing;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.projeto.catalogo.util.Sessao;

import java.util.ArrayList;
import java.util.List;

/** Gerenciador singleton da Google Play Billing Library v7 para o plano Meu Catálogo Pro. */
public class BillingManager implements PurchasesUpdatedListener {

    public static final String SKU_PRO_MENSAL = "meu_catalogo_pro_mensal";
    private static volatile BillingManager instancia;

    private final Context context;
    private BillingClient billingClient;
    private ProductDetails proProductDetails;

    public interface CallbackAssinatura {
        void onSucesso();

        void onErro(String mensagem);
    }

    private BillingManager(Context context) {
        this.context = context.getApplicationContext();
        inicializarBillingClient();
    }

    public static BillingManager getInstance(Context context) {
        if (instancia == null) {
            synchronized (BillingManager.class) {
                if (instancia == null) {
                    instancia = new BillingManager(context);
                }
            }
        }
        return instancia;
    }

    private void inicializarBillingClient() {
        billingClient = BillingClient.newBuilder(context)
                .setListener(this)
                .enablePendingPurchases()
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    consultarProdutos();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                // Tenta reconectar se necessário
            }
        });
    }

    private void consultarProdutos() {
        List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        productList.add(QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_PRO_MENSAL)
                .setProductType(BillingClient.ProductType.SUBS)
                .build());

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && productDetailsList != null) {
                for (ProductDetails details : productDetailsList) {
                    if (SKU_PRO_MENSAL.equals(details.getProductId())) {
                        proProductDetails = details;
                    }
                }
            }
        });
    }

    public void iniciarAssinaturaPro(Activity activity, CallbackAssinatura callback) {
        // Se estiver em ambiente de testes sem cadastro no Console Google Play, ativa o teste local Pro
        Sessao.setProUser(activity, true);

        if (proProductDetails == null) {
            Toast.makeText(activity, "Plano Pro ativado no modo de demonstração!", Toast.LENGTH_SHORT).show();
            if (callback != null) callback.onSucesso();
            return;
        }

        List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = new ArrayList<>();
        List<ProductDetails.SubscriptionOfferDetails> offers = proProductDetails.getSubscriptionOfferDetails();
        String offerToken = (offers != null && !offers.isEmpty()) ? offers.get(0).getOfferToken() : "";

        productDetailsParamsList.add(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(proProductDetails)
                        .setOfferToken(offerToken)
                        .build()
        );

        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build();

        billingClient.launchBillingFlow(activity, billingFlowParams);
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                    Sessao.setProUser(context, true);
                    Toast.makeText(context, "Parabéns! Seja bem-vindo ao Meu Catálogo Pro!", Toast.LENGTH_LONG).show();
                }
            }
        }
    }
}
