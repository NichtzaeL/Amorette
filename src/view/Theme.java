package view;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

public final class Theme {

    // Background colors
    public static final Color CREAM =
            new Color(248, 243, 234);       // #F8F3EA

    public static final Color WHITE =
            new Color(255, 253, 249);       // #FFFDF9

    public static final Color LIGHT_PINK =
            new Color(245, 226, 221);       // #F5E2DD

    // Main colors
    public static final Color DUSTY_ROSE =
            new Color(217, 166, 160);       // #D9A6A0

    public static final Color MOCHA =
            new Color(155, 120, 101);       // #9B7865

    public static final Color DARK_BROWN =
            new Color(73, 58, 51);          // #493A33

    // Supporting colors
    public static final Color SOFT_BROWN =
            new Color(190, 165, 148);       // #BEA594

    public static final Color LIGHT_BROWN =
            new Color(225, 211, 197);       // #E1D3C5

    public static final Color TEXT_GRAY =
            new Color(125, 112, 105);       // #7D7069

    public static final Color BORDER =
            new Color(232, 220, 208);       // #E8DCD0

    public static final Color SUCCESS =
            new Color(125, 151, 119);

    public static final Color WARNING =
            new Color(211, 164, 105);

    public static final Color DANGER =
            new Color(190, 112, 105);


    // FONT SETTINGS
    public static final String FONT_HEADING = "Georgia";
    public static final String FONT_BODY = "SansSerif";

    public static final Font TITLE =
            new Font(FONT_HEADING, Font.BOLD, 28);

    public static final Font SUBTITLE =
            new Font(FONT_HEADING, Font.PLAIN, 20);

    public static final Font HEADING =
            new Font(FONT_BODY, Font.BOLD, 18);

    public static final Font NORMAL =
            new Font(FONT_BODY, Font.PLAIN, 14);

    public static final Font SMALL =
            new Font(FONT_BODY, Font.PLAIN, 12);

    public static final Font BUTTON =
            new Font(FONT_BODY, Font.BOLD, 13);

    public static final Font LABEL =
            new Font(FONT_BODY, Font.BOLD, 14);


    // BORDER SETTINGS
    public static final Border SOFT_BORDER =
            BorderFactory.createLineBorder(BORDER, 1);

    public static final Border CARD_BORDER =
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            );

    public static final Border INPUT_BORDER =
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_BROWN, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
            );


    // SPACING SETTINGS
    public static final int PADDING_SMALL = 8;
    public static final int PADDING_MEDIUM = 15;
    public static final int PADDING_LARGE = 25;

    public static final int GAP_SMALL = 5;
    public static final int GAP_MEDIUM = 10;
    public static final int GAP_LARGE = 20;


    // CONSTRUCTOR
    private Theme() {
        // Prevent object creation
    }
}
