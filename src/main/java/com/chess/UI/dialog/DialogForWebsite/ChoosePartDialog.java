package com.chess.UI.dialog.DialogForWebsite;

import com.chess.Game.Data;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.WebsiteService;
import net.miginfocom.swing.MigLayout;

import java.awt.*;

public class ChoosePartDialog extends AbstractDialog<WebsiteService> {
    public ChoosePartDialog(AbstractDialog parent){
        super(parent, "选择势力", new Dimension(300, 200), WebsiteService.class);
        super.setModal(false);
        initChoosePartDialog();
    }
    private void initChoosePartDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Grid_Background,
                "选择势力", "黑体", 25, 50, 300, 200, 30, 1));
        setLayout(new MigLayout("insets 0", "20%[15%]5%[40%]20%", "20%[20%]5%[20%]5%[20%]10%"));

    }
}
