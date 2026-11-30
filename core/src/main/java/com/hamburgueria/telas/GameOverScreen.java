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
import com.hamburgueria.logica.RankingArquivo;

/** Tela apresentada quando o jogador perde todas as vidas. */
public class GameOverScreen extends ScreenAdapter {

    private static final float LARGURA_MUNDO = 960f;
    private static final float ALTURA_MUNDO = 640f;

    // Posicao e dimensoes do painel de resultados
    private static final float PAINEL_X = 490f;
    private static final float PAINEL_Y = 125f;
    private static final float PAINEL_LARGURA = 380f;
    private static final float PAINEL_ALTURA = 400f;

    private final HamburgueriaGame jogo;
    private final int pontos;
    private final int entregues;
    private final float tempo;
    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private SpriteBatch batch;
    private BitmapFont fonte;

    private Texture backgroundGameOver;
    private Texture painelResultado;

    private boolean salvou;

    public GameOverScreen(HamburgueriaGame jogo, int pontos,
                          int entregues, float tempo) {

        this.jogo = jogo;
        this.pontos = pontos;
        this.entregues = entregues;
        this.tempo = tempo;

        camera = new OrthographicCamera();

        viewport = new FitViewport(LARGURA_MUNDO, ALTURA_MUNDO, camera);
        viewport.apply();

        camera.position.set(LARGURA_MUNDO / 2f, ALTURA_MUNDO / 2f, 0f);
        camera.update();

        batch = new SpriteBatch();
        fonte = new BitmapFont();

        // Carrega o background de fim de jogo
        backgroundGameOver = new Texture(
                Gdx.files.internal("sprites/menu/background_gameover.png"));

        backgroundGameOver.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest);

        // Reutiliza a moldura existente
        painelResultado = new Texture(
                Gdx.files.internal("sprites/ui/assembly_frame.png"));

        painelResultado.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest);
    }

    @Override
    public void show() {
        if (salvou) return;
        salvou = true;
        RankingArquivo.salvar(jogo.getNomeJogador(), pontos);
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.R)) {

            jogo.iniciarPartida();
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            jogo.mostrarMenu();
            return;
        }

        ScreenUtils.clear(0.12f, 0.08f, 0.08f, 1f);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.setColor(Color.WHITE);

        // Background
        batch.draw(backgroundGameOver,
                0f, 0f,
                LARGURA_MUNDO, ALTURA_MUNDO);

        // Painel de resultados
        batch.draw(painelResultado,
                PAINEL_X,
                PAINEL_Y,
                PAINEL_LARGURA,
                PAINEL_ALTURA);

        // Titulo de fim de jogo
        fonte.setColor(new Color(1f, 0.35f, 0.25f, 1f));
        fonte.getData().setScale(2.2f);

        fonte.draw(batch, "FIM DE JOGO",
                PAINEL_X,
                PAINEL_Y + PAINEL_ALTURA - 75f,
                PAINEL_LARGURA,
                Align.center,
                false);

// Estatisticas da partida
        fonte.getData().setScale(1.3f);
        fonte.setColor(Color.WHITE);

        fonte.draw(batch, "Pontuação final: " + pontos,
                PAINEL_X,
                PAINEL_Y + PAINEL_ALTURA - 130f,
                PAINEL_LARGURA,
                Align.center,
                false);

        fonte.draw(batch, "Pedidos entregues: " + entregues,
                PAINEL_X,
                PAINEL_Y + PAINEL_ALTURA - 170f,
                PAINEL_LARGURA,
                Align.center,
                false);

        fonte.draw(batch,
                "Tempo sobrevivido: " + (int) tempo + " segundos",
                PAINEL_X,
                PAINEL_Y + PAINEL_ALTURA - 210f,
                PAINEL_LARGURA,
                Align.center,
                false);

// Informacao do ranking
        fonte.getData().setScale(1f);
        fonte.setColor(Color.LIGHT_GRAY);

        fonte.draw(batch,
                "Pontuação salva no ranking como\n" + nomeExibido(),
                PAINEL_X + 20f,
                PAINEL_Y + 150f,
                PAINEL_LARGURA - 40f,
                Align.center,
                true);

// Atalhos de teclado
        fonte.setColor(new Color(1f, 0.82f, 0.43f, 1f));
        fonte.getData().setScale(1f);

        fonte.draw(batch, "ENTER ou R - Jogar novamente",
                PAINEL_X,
                PAINEL_Y + 100f,
                PAINEL_LARGURA,
                Align.center,
                false);

        fonte.draw(batch, "ESC - Voltar ao menu",
                PAINEL_X,
                PAINEL_Y + 75f,
                PAINEL_LARGURA,
                Align.center,
                false);

        fonte.getData().setScale(1f);
        fonte.setColor(Color.WHITE);
        batch.end();
    }

    private String nomeExibido() {
        String nome = jogo.getNomeJogador();
        return nome == null ? "Jogador" : nome;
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

        if (backgroundGameOver != null) backgroundGameOver.dispose();
        if (painelResultado != null) painelResultado.dispose();

        batch = null;
        fonte = null;
        backgroundGameOver = null;
        painelResultado = null;
    }
}