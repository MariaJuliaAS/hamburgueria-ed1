package com.hamburgueria.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.hamburgueria.HamburgueriaGame;
import com.hamburgueria.logica.Loja;
import com.hamburgueria.logica.Partida;
import com.hamburgueria.logica.ResultadoCompra;
import com.hamburgueria.modelo.Ingrediente;

/** Loja entre os níveis. Teclas 1 a 4 compram; ENTER começa o próximo nível. */
public class LojaScreen extends ScreenAdapter {

    private static final float LARGURA_MUNDO = 960f;
    private static final float ALTURA_MUNDO = 640f;

    // Posição e tamanho da moldura
    private static final float PAINEL_X = 485f;
    private static final float PAINEL_Y = 45f;
    private static final float PAINEL_LARGURA = 415f;
    private static final float PAINEL_ALTURA = 550f;

    // Posição e tamanho das linhas da loja
    private static final float LINHA_X = PAINEL_X + 55f;
    private static final float LINHA_LARGURA = PAINEL_LARGURA - 110f;
    private static final float LINHA_ALTURA = 36f;
    private static final float LINHA_ESPACO = 6f;

    // Tamanho das sprites dos ingredientes
    private static final float INGREDIENTE_LARGURA = 52f;
    private static final float INGREDIENTE_ALTURA = 36f;

    private static final int[] TECLAS = {
            Input.Keys.NUM_1,
            Input.Keys.NUM_2,
            Input.Keys.NUM_3,
            Input.Keys.NUM_4
    };

    private final HamburgueriaGame jogo;
    private final Partida partida;
    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private SpriteBatch batch;
    private BitmapFont fonte;

    // Sprites da loja
    private Texture backgroundLevelComplete;
    private Texture painelLoja;
    private Texture[] spritesIngredientes;

    private Ingrediente[] itens;
    private String mensagem = "";

    public LojaScreen(HamburgueriaGame jogo, Partida partida) {
        this.jogo = jogo;
        this.partida = partida;

        camera = new OrthographicCamera();

        viewport = new FitViewport(
                LARGURA_MUNDO, ALTURA_MUNDO, camera);

        viewport.apply();

        camera.position.set(
                LARGURA_MUNDO / 2f,
                ALTURA_MUNDO / 2f,
                0f);

        camera.update();

        batch = new SpriteBatch();
        fonte = new BitmapFont();

        itens = Loja.itensAVenda(partida);

        carregarSprites();
    }

    private void carregarSprites() {

        // Background da tela de nível concluído
        backgroundLevelComplete = new Texture(
                Gdx.files.internal(
                        "sprites/menu/background_levelcomplete.png"));

        backgroundLevelComplete.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest);

        // Moldura reutilizada
        painelLoja = new Texture(
                Gdx.files.internal(
                        "sprites/ui/assembly_frame.png"));

        painelLoja.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest);

        // Sprites dos ingredientes
        String[] arquivos = {
                "pao",
                "carne",
                "queijo",
                "alface",
                "tomate",
                "cebola",
                "picles",
                "bacon",
                "ovo"
        };

        spritesIngredientes = new Texture[arquivos.length];

        for (int i = 0; i < arquivos.length; i++) {

            spritesIngredientes[i] = new Texture(
                    Gdx.files.internal(
                            "sprites/ingredientes/"
                                    + arquivos[i] + ".png"));

            spritesIngredientes[i].setFilter(
                    Texture.TextureFilter.Nearest,
                    Texture.TextureFilter.Nearest);
        }
    }

    @Override
    public void render(float delta) {

        // Avança para o próximo nível
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {

            jogo.continuarPartida(partida);
            return;
        }

        // Volta ao menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {

            jogo.mostrarMenu();
            return;
        }

        // Compra de ingredientes
        for (int i = 0; i < TECLAS.length && i < itens.length; i++) {

            if (Gdx.input.isKeyJustPressed(TECLAS[i])) {

                comprar(itens[i]);
                break;
            }
        }

        ScreenUtils.clear(0.12f, 0.10f, 0.09f, 1f);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.setColor(Color.WHITE);

        // Background
        batch.draw(backgroundLevelComplete,
                0f, 0f,
                LARGURA_MUNDO,
                ALTURA_MUNDO);

        // Moldura da loja
        batch.draw(painelLoja,
                PAINEL_X,
                PAINEL_Y,
                PAINEL_LARGURA,
                PAINEL_ALTURA);

        // Título do nível concluído
        fonte.setColor(new Color(1f, 0.82f, 0.43f, 1f));
        fonte.getData().setScale(1.8f);

        fonte.draw(batch,
                "NÍVEL " + partida.getNivel() + " CONCLUÍDO!",
                PAINEL_X,
                PAINEL_Y + PAINEL_ALTURA - 85f,
                PAINEL_LARGURA,
                Align.center,
                false);

        // Recompensa do nível
        fonte.getData().setScale(1f);
        fonte.setColor(Color.WHITE);

        fonte.draw(batch,
                "Recompensa: +" + Partida.BONUS_NIVEL_PONTOS
                        + " pontos e +"
                        + partida.getUltimaRecompensaMoedas()
                        + " moedas",
                PAINEL_X + 30f,
                PAINEL_Y + PAINEL_ALTURA - 120f,
                PAINEL_LARGURA - 60f,
                Align.center,
                true);

        // Pontos e moedas atuais
        fonte.getData().setScale(1.1f);
        fonte.setColor(new Color(1f, 0.88f, 0.55f, 1f));

        fonte.draw(batch,
                "Pontos: " + partida.getPontos()
                        + "     Moedas: " + partida.getMoedas(),
                PAINEL_X,
                PAINEL_Y + PAINEL_ALTURA - 150f,
                PAINEL_LARGURA,
                Align.center,
                false);

        // Título da loja
        fonte.getData().setScale(1.2f);
        fonte.setColor(new Color(1f, 0.82f, 0.43f, 1f));

        fonte.draw(batch,
                "LOJA DE INGREDIENTES",
                PAINEL_X,
                PAINEL_Y + PAINEL_ALTURA - 185f,
                PAINEL_LARGURA,
                Align.center,
                false);

        // Mensagem quando todos os ingredientes forem comprados
        if (itens.length == 0) {

            fonte.getData().setScale(1.1f);
            fonte.setColor(new Color(0.7f, 1f, 0.6f, 1f));

            fonte.draw(batch,
                    "Parabéns!\nVocê já comprou todos\nos ingredientes!",
                    PAINEL_X + 40f,
                    PAINEL_Y + PAINEL_ALTURA - 265f,
                    PAINEL_LARGURA - 80f,
                    Align.center,
                    true);
        }

        // Ingredientes disponíveis para compra
        for (int i = 0; i < itens.length; i++) {

            float y = linhaY(i);

            boolean podePagar =
                    partida.getMoedas() >= itens[i].getPreco();

            fonte.getData().setScale(1.05f);
            fonte.setColor(Color.WHITE);

            // Número da tecla de compra
            fonte.draw(batch,
                    "[" + (i + 1) + "]",
                    LINHA_X,
                    y + 25f);

            // Sprite do ingrediente
            Texture sprite =
                    spritesIngredientes[itens[i].ordinal()];

            // Mantém a proporção original da imagem
            float escala = Math.min(
                    INGREDIENTE_LARGURA / sprite.getWidth(),
                    INGREDIENTE_ALTURA / sprite.getHeight());

            float largura = sprite.getWidth() * escala;
            float altura = sprite.getHeight() * escala;

            batch.draw(sprite,
                    LINHA_X + 30f
                            + (INGREDIENTE_LARGURA - largura) / 2f,
                    y + (LINHA_ALTURA - altura) / 2f,
                    largura,
                    altura);

            // Nome do ingrediente
            fonte.draw(batch,
                    itens[i].getNome(),
                    LINHA_X + 88f,
                    y + 25f);

            // Preço do ingrediente
            fonte.setColor(podePagar
                    ? new Color(0.6f, 1f, 0.6f, 1f)
                    : new Color(1f, 0.6f, 0.6f, 1f));

            fonte.draw(batch,
                    itens[i].getPreco() + " moedas",
                    LINHA_X,
                    y + 25f,
                    LINHA_LARGURA,
                    Align.right,
                    false);
        }

        // Mensagem de compra
        fonte.getData().setScale(0.85f);
        fonte.setColor(new Color(0.6f, 0.9f, 1f, 1f));

        fonte.draw(batch,
                mensagem,
                PAINEL_X + 45f,
                PAINEL_Y + 180f,
                PAINEL_LARGURA - 90f,
                Align.center,
                true);

        // Informações do próximo nível
        fonte.getData().setScale(0.95f);
        fonte.setColor(Color.LIGHT_GRAY);

        fonte.draw(batch,
                "Próximo: nível " + (partida.getNivel() + 1)
                        + "\nMeta de "
                        + (Partida.META_BASE
                        + partida.getNivel() * Partida.META_POR_NIVEL)
                        + " entregas"
                        + " | Até "
                        + Math.min(8, 4 + partida.getNivel())
                        + " ingredientes",
                PAINEL_X + 40f,
                PAINEL_Y + 140f,
                PAINEL_LARGURA - 80f,
                Align.center,
                true);

        // Atalhos de teclado
        fonte.getData().setScale(0.95f);
        fonte.setColor(new Color(1f, 0.82f, 0.43f, 1f));

        fonte.draw(batch,
                "1-4: Comprar | ENTER: Próximo nível",
                PAINEL_X + 30f,
                PAINEL_Y + 95f,
                PAINEL_LARGURA - 60f,
                Align.center,
                false);

        fonte.draw(batch,
                "ESC: Voltar ao menu",
                PAINEL_X,
                PAINEL_Y + 75f,
                PAINEL_LARGURA,
                Align.center,
                false);

        fonte.getData().setScale(1f);
        fonte.setColor(Color.WHITE);

        batch.end();
    }

    private void comprar(Ingrediente ingrediente) {

        ResultadoCompra resultado =
                Loja.comprar(partida, ingrediente);

        switch (resultado) {

            case COMPRADO:

                mensagem = ingrediente.getNome()
                        + " liberado! Use a tecla "
                        + (ingrediente.ordinal() + 1)
                        + " na cozinha.";

                itens = Loja.itensAVenda(partida);
                break;

            case SEM_MOEDAS:

                mensagem = "Moedas insuficientes para comprar "
                        + ingrediente.getNome() + ".";
                break;

            default:

                mensagem = "Você já tem "
                        + ingrediente.getNome() + ".";
                break;
        }
    }

    private float linhaY(int indice) {

        return PAINEL_Y + PAINEL_ALTURA - 240f
                - indice * (LINHA_ALTURA + LINHA_ESPACO);
    }

    @Override
    public void resize(int width, int height) {

        viewport.update(width, height, true);
    }

    @Override
    public void hide() {

        dispose();
    }

    @Override
    public void dispose() {

        if (batch != null) batch.dispose();
        if (fonte != null) fonte.dispose();

        if (backgroundLevelComplete != null) {
            backgroundLevelComplete.dispose();
        }

        if (painelLoja != null) {
            painelLoja.dispose();
        }

        if (spritesIngredientes != null) {

            for (Texture sprite : spritesIngredientes) {

                if (sprite != null) sprite.dispose();
            }
        }

        batch = null;
        fonte = null;
        backgroundLevelComplete = null;
        painelLoja = null;
        spritesIngredientes = null;
    }
}