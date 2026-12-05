package com.ecotech.app.adapters;

import com.ecotech.app.R;
import com.ecotech.app.models.Equipamento;

/** Mapeia os marcadores demo para ilustrações vetoriais locais. */
public final class DemoEquipamentoVisual {

    private DemoEquipamentoVisual() {
    }

    public static int drawable(Equipamento equipamento) {
        String descricao = equipamento == null ? null : equipamento.getDescricao();
        if (descricao == null) return 0;
        if (descricao.contains("[DEMO ECOTECH:NOTEBOOK_DELL]")) return R.drawable.demo_notebook;
        if (descricao.contains("[DEMO ECOTECH:MONITOR_LG]")) return R.drawable.demo_monitor;
        if (descricao.contains("[DEMO ECOTECH:IMPRESSORA_HP]")) return R.drawable.demo_impressora;
        if (descricao.contains("[DEMO ECOTECH:TECLADO_USB]")) return R.drawable.demo_teclado;
        if (descricao.contains("[DEMO ECOTECH:MOUSE_SEM_FIO]")) return R.drawable.demo_mouse;
        if (descricao.contains("[DEMO ECOTECH:SMARTPHONE_SAMSUNG]")) return R.drawable.demo_smartphone;
        if (descricao.contains("[DEMO ECOTECH:TABLET_LENOVO]")) return R.drawable.demo_tablet;
        if (descricao.contains("[DEMO ECOTECH:TELEVISOR_LED]")) return R.drawable.demo_televisor;
        if (descricao.contains("[DEMO ECOTECH:LIQUIDIFICADOR]")) return R.drawable.demo_liquidificador;
        if (descricao.contains("[DEMO ECOTECH:MICRO_ONDAS]")) return R.drawable.demo_microondas;
        return 0;
    }
}
