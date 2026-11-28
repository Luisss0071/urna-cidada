package br.unijorge.urnacidada.ui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import java.awt.Toolkit;
import java.net.URL;

public final class SomUrna {

    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat FORMATO_SINTETICO = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);

    // Bipe sintetizado em memória para resposta imediata nas teclas numéricas
    private static final byte[] BUFFER_TECLA = gerarOnda(new int[]{880}, new int[]{48});
    private static final Clip[] POOL_TECLAS = criarPoolSintetico(BUFFER_TECLA, 4);
    private static int indicePool = 0;

    // Seus arquivos .wav reais pré-carregados da pasta src/main/resources/sons/
    private static final Clip CLIP_CONFIRMA_INTERMEDIARIO = carregarWav("/sons/confirma_intermediario.wav");
    private static final Clip CLIP_FIM = carregarWav("/sons/fim.wav");
    private static final Clip CLIP_ERRO = carregarWav("/sons/erro.wav");

    private SomUrna() {
    }

    public static void tocarTecla() {
        if (POOL_TECLAS != null) {
            Clip clip = POOL_TECLAS[indicePool];
            indicePool = (indicePool + 1) % POOL_TECLAS.length;
            disparar(clip);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    public static void tocarConfirmacaoIntermediaria() {
        if (CLIP_CONFIRMA_INTERMEDIARIO != null) {
            disparar(CLIP_CONFIRMA_INTERMEDIARIO);
        } else {
            tocarTecla();
        }
    }

    public static void tocarFimVotacao() {
        if (CLIP_FIM != null) {
            disparar(CLIP_FIM);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    public static void tocarErro() {
        if (CLIP_ERRO != null) {
            disparar(CLIP_ERRO);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private static void disparar(Clip clip) {
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    private static Clip carregarWav(String caminho) {
        try {
            URL url = SomUrna.class.getResource(caminho);
            if (url == null) return null;
            try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(url)) {
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                return clip;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static Clip[] criarPoolSintetico(byte[] buffer, int tamanho) {
        try {
            Clip[] pool = new Clip[tamanho];
            for (int i = 0; i < tamanho; i++) {
                Clip c = AudioSystem.getClip();
                c.open(FORMATO_SINTETICO, buffer, 0, buffer.length);
                pool[i] = c;
            }
            return pool;
        } catch (LineUnavailableException | IllegalArgumentException e) {
            return null;
        }
    }

    private static byte[] gerarOnda(int[] frequenciasHz, int[] duracoesMs) {
        int totalSamples = 0;
        for (int d : duracoesMs) {
            totalSamples += (int) ((d / 1000.0) * SAMPLE_RATE);
        }
        byte[] buffer = new byte[totalSamples];
        int offset = 0;
        for (int i = 0; i < frequenciasHz.length; i++) {
            int samples = (int) ((duracoesMs[i] / 1000.0) * SAMPLE_RATE);
            double freq = frequenciasHz[i];
            for (int s = 0; s < samples && (offset + s) < buffer.length; s++) {
                double angle = 2.0 * Math.PI * s * freq / SAMPLE_RATE;
                buffer[offset + s] = (byte) (Math.sin(angle) * 55);
            }
            offset += samples;
        }
        return buffer;
    }
}