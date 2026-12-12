package br.edu.login;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/** Desenhos vetoriais pixelados inspirados nos mockups do portal. */
final class PixelArte {
    private static final Color VINHO = Color.web("#301c2a");
    private static final Color MADEIRA = Color.web("#674937");
    private static final Color FOLHA = Color.web("#638769");
    private static final Color CLARA = Color.web("#a2bc7f");

    static Canvas estante() {
        var tela = new Canvas(264, 82);
        var g = tela.getGraphicsContext2D();
        var livros = new Color[]{FOLHA, Color.web("#7c5560"), CLARA, Color.web("#b7905e")};
        for (int i = 0; i < 10; i++) {
            int x = 54 + 15 * i, h = 23 + (i * 17 % 29);
            ret(g, VINHO, x, 64 - h, 13, h);
            ret(g, livros[i % livros.length], x + 2, 66 - h, 9, h - 3);
            ret(g, VINHO, x + 2, 71 - h, 9, 2);
            ret(g, Color.web("#dce3ab"), x + 5, 77 - h, 3, 6);
        }
        vaso(g, 25); vaso(g, 215);
        ret(g, VINHO, 8, 63, 248, 11); ret(g, MADEIRA, 10, 65, 244, 5);
        ret(g, VINHO, 30, 74, 9, 8); ret(g, VINHO, 221, 74, 9, 8);
        return tela;
    }

    private static void vaso(GraphicsContext g, int x) {
        ret(g, VINHO, x + 2, 48, 22, 16); ret(g, MADEIRA, x + 5, 51, 16, 10);
        ret(g, FOLHA, x + 11, 26, 4, 22); ret(g, FOLHA, x, 29, 11, 6);
        ret(g, CLARA, x + 2, 27, 7, 4); ret(g, FOLHA, x + 14, 33, 12, 6);
        ret(g, CLARA, x + 18, 31, 7, 4); ret(g, FOLHA, x + 9, 21, 8, 6);
    }

    static Region moldura() {
        return new Region() {
            final Canvas tela = new Canvas();
            { getChildren().add(tela); setMouseTransparent(true); }
            @Override protected void layoutChildren() {
                double w = getWidth(), h = getHeight(); tela.setWidth(w); tela.setHeight(h);
                if (w < 55 || h < 55) return;
                var g = tela.getGraphicsContext2D(); g.clearRect(0,0,w,h);
                g.setStroke(Color.web("#879a6d")); g.setLineWidth(4); g.strokeRect(10,10,w-20,h-20);
                g.setLineWidth(2); g.strokeRect(17,17,w-34,h-34);
                // Mantenha a arte nas bordas e fora da área interativa.
                for (int i=0; i<4; i++) {
                    int y = 25+i*12, x=25+i*6;
                    ret(g,FOLHA,x,y,15,5); ret(g,CLARA,x+3,y-4,8,4);
                    ret(g,FOLHA,w-x-15,y,15,5); ret(g,CLARA,w-x-11,y-4,8,4);
                    ret(g,FOLHA,x,h-y,15,5); ret(g,FOLHA,w-x-15,h-y,15,5);
                }
            }
        };
    }

    private static void ret(GraphicsContext g, Color cor, double x, double y, double w, double h) {
        g.setFill(cor); g.fillRect(x,y,w,h);
    }
}
