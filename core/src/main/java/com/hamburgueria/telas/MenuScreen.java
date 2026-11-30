
package com.hamburgueria.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.hamburgueria.HamburgueriaGame;
import com.hamburgueria.logica.RankingArquivo;
import com.hamburgueria.modelo.RegistroRanking;

public class MenuScreen extends ScreenAdapter {

    private static final float LARGURA_MUNDO = 960f;
    private static final float ALTURA_MUNDO = 640f;
    private static final int TAMANHO_TOP = 5;

    private final HamburgueriaGame jogo;
    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private SpriteBatch batch;
    private ShapeRenderer formas;
    private BitmapFont fonte;

    private final GlyphLayout layout = new GlyphLayout();
    private final Vector2 mouse = new Vector2();

    // Texturas do menu
    private Texture fundoMenu;
    private Texture campoJogador;
    private Texture botaoSubstituir;
    private Texture botaoJogar;
    private Texture botaoRanking;
    private Texture botaoSair;

    // Posicao e tamanho dos elementos: X, Y, largura, altura
    private final Rectangle areaNome =
            new Rectangle(320f, 330f, 278f, 54f);

    private final Rectangle areaSubstituir =
            new Rectangle(602f, 332f, 50f, 50f);

    private final Rectangle areaJogar =
            new Rectangle(310f, 224f, 346f, 85f);

    private final Rectangle areaRanking =
            new Rectangle(305f, 167f, 193f, 66f);

    private final Rectangle areaSair =
            new Rectangle(470f, 167f, 193f, 66.5f);

    // Elementos da janela de ranking
    private final Rectangle areaPainelRanking =
            new Rectangle(210f, 105f, 540f, 430f);

    private final Rectangle areaFecharRanking =
            new Rectangle(700f, 485f, 32f, 32f);

    private final Rectangle areaPesquisar =
            new Rectangle(340f, 195f, 280f, 42f);

    private final RegistroRanking[] ranking;
    private final RegistroRanking[] topo;

    private String resultadoBusca = "";
    private final CampoTexto campo = new CampoTexto();

    private boolean digitandoNome;
    private boolean rankingAberto = false;

    public MenuScreen(HamburgueriaGame jogo) {

        this.jogo = jogo;

        camera = new OrthographicCamera();

        viewport = new FitViewport(
                LARGURA_MUNDO,
                ALTURA_MUNDO,
                camera
        );

        viewport.apply(true);
        camera.update();

        batch = new SpriteBatch();
        formas = new ShapeRenderer();
        fonte = new BitmapFont();

        // Carrega as artes aprovadas
        fundoMenu = carregarTextura(
                "sprites/menu/background_menu.png");

        campoJogador = carregarTextura(
                "sprites/hud/painel.png");

        botaoSubstituir = carregarTextura(
                "sprites/menu/botao_substituir.png");

        botaoJogar = carregarTextura(
                "sprites/menu/botao_jogar.png");

        botaoRanking = carregarTextura(
                "sprites/menu/botao_ranking.png");

        botaoSair = carregarTextura(
                "sprites/menu/botao_sair.png");

        // Preserva o carregamento e a ordenacao do ranking
        ranking = RankingArquivo.carregar();

        topo = RankingArquivo.melhores(
                RankingArquivo.melhoresPorJogador(ranking),
                TAMANHO_TOP
        );
    }

    private Texture carregarTextura(String caminho) {

        Texture textura = new Texture(
                Gdx.files.internal(caminho)
        );

        // Preserva a estetica pixel art
        textura.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest
        );

        return textura;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(campo);
    }

    @Override
    public void render(float delta) {

        // Converte a posicao do mouse para as coordenadas do jogo
        mouse.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouse);

        boolean acabou = campo.terminou();

        if (acabou) {
            tratarResultado();
        }

        if (!acabou && !campo.isAtivo()) {

            if (jogo.getNomeJogador() == null) {
                pedirNome();

            } else if (rankingAberto) {

                controlarRanking();

            } else {

                if (controlarMenu()) {
                    return;
                }
            }
        }

        ScreenUtils.clear(0.12f, 0.10f, 0.09f, 1f);

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.setColor(Color.WHITE);

        // Primeira camada: ilustracao de fundo
        batch.draw(
                fundoMenu,
                0f,
                0f,
                LARGURA_MUNDO,
                ALTURA_MUNDO
        );

        // Segunda camada: sprites do menu
        desenharSprite(campoJogador, areaNome);

        desenharBotao(botaoSubstituir, areaSubstituir);
        desenharBotao(botaoJogar, areaJogar);
        desenharBotao(botaoRanking, areaRanking);
        desenharBotao(botaoSair, areaSair);

        // Terceira camada: nome dinamico do jogador
        String nome = jogo.getNomeJogador();

        fonte.setColor(Color.WHITE);
        fonte.getData().setScale(1.5f);

        desenharTextoCentralizado(
                nome == null ? "-" : nome,
                areaNome
        );

        batch.end();

        // Quarta camada: janela secundaria do ranking
        if (rankingAberto) {
            desenharRanking();
        }

        // Quinta camada: caixa de digitacao existente
        fonte.getData().setScale(1f);

        campo.desenhar(
                camera.combined,
                formas,
                batch,
                fonte,
                delta
        );
    }

    private void desenharSprite(
            Texture textura,
            Rectangle area) {

        batch.draw(
                textura,
                area.x,
                area.y,
                area.width,
                area.height
        );
    }

    private void desenharBotao(
            Texture textura,
            Rectangle area) {

        // Realce quando o mouse passa sobre o botao
        if (!rankingAberto
                && !campo.isAtivo()
                && area.contains(mouse)) {

            batch.setColor(1f, 1f, 0.82f, 1f);

        } else {

            batch.setColor(Color.WHITE);
        }

        desenharSprite(textura, area);

        batch.setColor(Color.WHITE);
    }

    private void desenharTextoCentralizado(
            String texto,
            Rectangle area) {

        layout.setText(fonte, texto);

        float x = area.x
                + (area.width - layout.width) / 2f;

        float y = area.y
                + (area.height + layout.height) / 2f;

        fonte.draw(batch, layout, x, y);
    }

    // Retorna true quando o jogo muda de tela ou encerra
    private boolean controlarMenu() {

        boolean clique = Gdx.input.isButtonJustPressed(
                Input.Buttons.LEFT
        );

        // Trocar nome
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)
                || (clique && areaSubstituir.contains(mouse))
                || (clique && areaNome.contains(mouse))) {

            pedirNome();
            return false;
        }

        // Abrir ranking pelo mouse
        if (clique && areaRanking.contains(mouse)) {

            rankingAberto = true;
            return false;
        }

        // Atalho B: pesquisa de pontuacao
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {

            rankingAberto = true;
            pedirPontuacao();
            return false;
        }

        // Iniciar partida
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || (clique && areaJogar.contains(mouse))) {

            jogo.iniciarPartida();
            return true;
        }

        // Encerrar jogo
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                || (clique && areaSair.contains(mouse))) {

            Gdx.app.exit();
            return true;
        }

        return false;
    }

    private void controlarRanking() {

        boolean clique = Gdx.input.isButtonJustPressed(
                Input.Buttons.LEFT
        );

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                || (clique && areaFecharRanking.contains(mouse))) {

            rankingAberto = false;
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.B)
                || (clique && areaPesquisar.contains(mouse))) {

            pedirPontuacao();
        }
    }

    private void desenharRanking() {

        formas.setProjectionMatrix(camera.combined);

        formas.begin(ShapeRenderer.ShapeType.Filled);

        // Contorno do painel
        formas.setColor(0.72f, 0.43f, 0.19f, 1f);

        formas.rect(
                areaPainelRanking.x - 4f,
                areaPainelRanking.y - 4f,
                areaPainelRanking.width + 8f,
                areaPainelRanking.height + 8f
        );

        // Fundo marrom do ranking
        formas.setColor(0.25f, 0.13f, 0.08f, 1f);

        formas.rect(
                areaPainelRanking.x,
                areaPainelRanking.y,
                areaPainelRanking.width,
                areaPainelRanking.height
        );

        // Botao de fechar
        formas.setColor(0.55f, 0.19f, 0.13f, 1f);

        formas.rect(
                areaFecharRanking.x,
                areaFecharRanking.y,
                areaFecharRanking.width,
                areaFecharRanking.height
        );

        // Botao de pesquisa
        formas.setColor(0.48f, 0.28f, 0.13f, 1f);

        formas.rect(
                areaPesquisar.x,
                areaPesquisar.y,
                areaPesquisar.width,
                areaPesquisar.height
        );

        formas.end();

        batch.begin();

        fonte.setColor(1f, 0.82f, 0.43f, 1f);
        fonte.getData().setScale(2f);

        desenharTextoCentralizado(
                "RANKING",
                new Rectangle(260f, 475f, 440f, 42f)
        );

        fonte.getData().setScale(1.4f);
        fonte.setColor(Color.WHITE);

        desenharTextoCentralizado(
                "X",
                areaFecharRanking
        );

        fonte.getData().setScale(1.2f);
        fonte.setColor(1f, 0.82f, 0.43f, 1f);

        desenharTextoCentralizado(
                "TOP 5 JOGADORES",
                new Rectangle(260f, 438f, 440f, 32f)
        );

        fonte.setColor(Color.WHITE);

        if (topo.length == 0) {

            desenharTextoCentralizado(
                    "Nenhuma partida registrada",
                    new Rectangle(260f, 350f, 440f, 30f)
            );
        }

        // Mantem a exibicao dos melhores jogadores
        for (int i = 0; i < topo.length; i++) {

            float y = 420f - i * 32f;

            fonte.draw(
                    batch,
                    (i + 1) + ". " + topo[i].getNome(),
                    260f,
                    y
            );

            String pontos = topo[i].getPontos() + " pts";

            layout.setText(fonte, pontos);

            fonte.draw(
                    batch,
                    pontos,
                    700f - layout.width,
                    y
            );
        }

        fonte.setColor(Color.WHITE);

        desenharTextoCentralizado(
                "Pesquisar pontuação",
                areaPesquisar
        );

        fonte.getData().setScale(1f);
        fonte.setColor(1f, 0.82f, 0.43f, 1f);

        desenharTextoCentralizado(
                resultadoBusca,
                new Rectangle(230f, 125f, 500f, 50f)
        );

        batch.end();
    }

    private void pedirNome() {

        digitandoNome = true;

        campo.abrir(
                "Nome do jogador",
                jogo.getNomeJogador(),
                12,
                false
        );
    }

    private void pedirPontuacao() {

        digitandoNome = false;

        campo.abrir(
                "Pesquisar pontuação no ranking",
                "",
                9,
                true
        );
    }

    private void tratarResultado() {

        String texto = campo.getResultado();

        if (digitandoNome) {

            if (texto != null && !texto.trim().isEmpty()) {

                jogo.setNomeJogador(texto);

            } else if (jogo.getNomeJogador() == null) {

                jogo.setNomeJogador("Jogador");
            }

        } else if (texto != null && !texto.trim().isEmpty()) {

            buscarPontuacao(texto.trim());
        }
    }

    // Preserva a busca binaria original
    private void buscarPontuacao(String texto) {

        int pontos;

        try {

            pontos = Integer.parseInt(texto);

        } catch (NumberFormatException erro) {

            resultadoBusca = "Digite apenas numeros inteiros";
            return;
        }

        int posicao = RankingArquivo.buscarPontuacao(
                ranking,
                pontos
        );

        if (posicao == -1) {

            resultadoBusca =
                    "Pontuação " + pontos + " não encontrada";

        } else {

            resultadoBusca =
                    "Pontuação " + pontos
                            + ": " + posicao + "o lugar ("
                            + ranking[posicao - 1].getNome() + ")";
        }
    }

    @Override
    public void resize(int width, int height) {

        viewport.update(width, height, true);
    }

    @Override
    public void hide() {

        Gdx.input.setInputProcessor(null);
        dispose();
    }

    @Override
    public void dispose() {

        if (batch != null) batch.dispose();
        if (formas != null) formas.dispose();
        if (fonte != null) fonte.dispose();

        if (fundoMenu != null) fundoMenu.dispose();
        if (campoJogador != null) campoJogador.dispose();
        if (botaoSubstituir != null) botaoSubstituir.dispose();
        if (botaoJogar != null) botaoJogar.dispose();
        if (botaoRanking != null) botaoRanking.dispose();
        if (botaoSair != null) botaoSair.dispose();

        batch = null;
        formas = null;
        fonte = null;

        fundoMenu = null;
        campoJogador = null;
        botaoSubstituir = null;
        botaoJogar = null;
        botaoRanking = null;
        botaoSair = null;
    }
}
