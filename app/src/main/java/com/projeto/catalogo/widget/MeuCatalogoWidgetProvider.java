package com.projeto.catalogo.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.projeto.catalogo.R;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.StatusItem;
import com.projeto.catalogo.ui.MainActivity;
import com.projeto.catalogo.util.Sessao;

import java.util.List;
import java.util.concurrent.Executors;

/** Provider do Widget para Tela Inicial do Android (4x2). */
public class MeuCatalogoWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            atualizarWidget(context, appWidgetManager, appWidgetId);
        }
    }

    private static void atualizarWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_meu_catalogo);

        Intent intentApp = new Intent(context, MainActivity.class);
        PendingIntent pendingApp = PendingIntent.getActivity(
                context, 0, intentApp, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widgetTvTitulo, pendingApp);
        views.setOnClickPendingIntent(R.id.widgetTvSubtitulo, pendingApp);
        views.setOnClickPendingIntent(R.id.widgetBtnRoleta, pendingApp);

        String userId = Sessao.getUserId(context);
        if (!userId.isEmpty()) {
            Executors.newSingleThreadExecutor().execute(() -> {
                List<ItemSalvo> queroVer = AppDatabase.getInstance(context).itemDao().buscarTodosPorStatus(userId, StatusItem.QUERO_VER);
                if (queroVer != null && !queroVer.isEmpty()) {
                    ItemSalvo proximo = queroVer.get(0);
                    views.setTextViewText(R.id.widgetTvTitulo, "🎲 " + proximo.getTitulo());
                    views.setTextViewText(R.id.widgetTvSubtitulo, "Próximo da sua lista (" + proximo.getTipoRotulo() + ")");
                } else {
                    views.setTextViewText(R.id.widgetTvTitulo, "Sua lista está vazia");
                    views.setTextViewText(R.id.widgetTvSubtitulo, "Toque para buscar filmes e jogos");
                }
                appWidgetManager.updateAppWidget(appWidgetId, views);
            });
        } else {
            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}
