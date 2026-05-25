package com.NCFrontend.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

/**
 * AudioManager — Singleton terpusat untuk semua audio dalam game.
 *
 * BGM (Background Music):
 *   - "Bgm awal.mp3"       → Menu utama / layar awal
 *   - "bgm sysadmin.mp3"   → Gameplay saat bermain sebagai Sysadmin
 *   - "bgm omega.mp3"      → Gameplay saat bermain sebagai OMEGA
 *
 * SFX (Sound Effects):
 *   - "Normal Hit.mp3"         → Serangan biasa (HIT)
 *   - "Critical Hit.mp3"       → Serangan kritis (CRITICAL)
 *   - "Hit Miss.mp3"           → Serangan meleset (MISS/BLOCKED)
 *   - "kartu mati.mp3"         → Kartu dihancurkan / mati
 *   - "kartu ditimpa.mp3"      → Kartu ditimpa/diganti di arena
 *   - "buff effect.mp3"        → Efek buff/heal terpicu
 *   - "bomb meledak.mp3"       → Serangan bersifat ledakan (Fork Bomb, dll)
 *   - "shield.mp3"             → Vanguard / efek block/shield aktif
 *   - "Sci fi click.mp3"       → Klik tombol umum UI
 *   - "click card popup.mp3"   → Membuka popup kartu / detail card
 *   - "click the gacha button.mp3" → Menekan tombol pull gacha
 *   - "gacha flip card.mp3"    → Animasi flip kartu gacha
 */
public class AudioManager {

    private static AudioManager instance;

    // BGM
    private Music bgmMenu;
    private Music bgmSysadmin;
    private Music bgmOmega;
    private Music currentBgm;

    // SFX
    private Sound sfxNormalHit;
    private Sound sfxCriticalHit;
    private Sound sfxHitMiss;
    private Sound sfxCardDied;
    private Sound sfxCardReplaced;
    private Sound sfxBuffEffect;
    private Sound sfxBomb;
    private Sound sfxShield;
    private Sound sfxClick;
    private Sound sfxCardPopup;
    private Sound sfxGachaButton;
    private Sound sfxGachaFlip;

    private float bgmVolume = 0.6f;
    private float sfxVolume = 1.0f;

    private AudioManager() {
        loadAll();
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    private void loadAll() {
        try { bgmMenu      = Gdx.audio.newMusic(Gdx.files.internal("audio/Bgm awal.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: Bgm awal.mp3 - " + e.getMessage()); }
        try { bgmSysadmin  = Gdx.audio.newMusic(Gdx.files.internal("audio/bgm sysadmin.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: bgm sysadmin.mp3 - " + e.getMessage()); }
        try { bgmOmega     = Gdx.audio.newMusic(Gdx.files.internal("audio/bgm omega.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: bgm omega.mp3 - " + e.getMessage()); }

        try { sfxNormalHit    = Gdx.audio.newSound(Gdx.files.internal("audio/Normal Hit.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: Normal Hit.mp3"); }
        try { sfxCriticalHit  = Gdx.audio.newSound(Gdx.files.internal("audio/Critical Hit.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: Critical Hit.mp3"); }
        try { sfxHitMiss      = Gdx.audio.newSound(Gdx.files.internal("audio/Hit Miss.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: Hit Miss.mp3"); }
        try { sfxCardDied     = Gdx.audio.newSound(Gdx.files.internal("audio/kartu mati.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: kartu mati.mp3"); }
        try { sfxCardReplaced = Gdx.audio.newSound(Gdx.files.internal("audio/kartu ditimpa.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: kartu ditimpa.mp3"); }
        try { sfxBuffEffect   = Gdx.audio.newSound(Gdx.files.internal("audio/buff effect.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: buff effect.mp3"); }
        try { sfxBomb         = Gdx.audio.newSound(Gdx.files.internal("audio/bomb meledak.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: bomb meledak.mp3"); }
        try { sfxShield       = Gdx.audio.newSound(Gdx.files.internal("audio/shield.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: shield.mp3"); }
        try { sfxClick        = Gdx.audio.newSound(Gdx.files.internal("audio/Sci fi click.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: Sci fi click.mp3"); }
        try { sfxCardPopup    = Gdx.audio.newSound(Gdx.files.internal("audio/click card popup.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: click card popup.mp3"); }
        try { sfxGachaButton  = Gdx.audio.newSound(Gdx.files.internal("audio/click the gacha button.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: click the gacha button.mp3"); }
        try { sfxGachaFlip    = Gdx.audio.newSound(Gdx.files.internal("audio/gacha flip card.mp3")); } catch (Exception e) { Gdx.app.log("Audio", "Gagal load: gacha flip card.mp3"); }
    }

    // =========================================================
    //  BGM CONTROL
    // =========================================================

    /** Putar BGM Menu Utama */
    public void playMenuBgm() {
        playBgm(bgmMenu);
    }

    /** Putar BGM sesuai faction ("Sysadmin" atau "OMEGA") */
    public void playGameplayBgm(String faction) {
        if (faction != null && faction.equalsIgnoreCase("OMEGA")) {
            playBgm(bgmOmega);
        } else {
            playBgm(bgmSysadmin);
        }
    }

    private void playBgm(Music music) {
        if (currentBgm != null && currentBgm.isPlaying()) {
            currentBgm.stop();
        }
        currentBgm = music;
        if (currentBgm != null) {
            currentBgm.setLooping(true);
            currentBgm.setVolume(bgmVolume);
            currentBgm.play();
        }
    }

    public void stopBgm() {
        if (currentBgm != null) currentBgm.stop();
    }

    public void pauseBgm() {
        if (currentBgm != null) currentBgm.pause();
    }

    public void resumeBgm() {
        if (currentBgm != null && !currentBgm.isPlaying()) currentBgm.play();
    }

    public void setBgmVolume(float volume) {
        bgmVolume = Math.max(0f, Math.min(1f, volume));
        if (currentBgm != null) currentBgm.setVolume(bgmVolume);
    }

    public float getBgmVolume() { return bgmVolume; }

    public void setSfxVolume(float volume) {
        sfxVolume = Math.max(0f, Math.min(1f, volume));
    }

    public float getSfxVolume() { return sfxVolume; }

    // =========================================================
    //  SFX PLAY METHODS
    // =========================================================

    /** Klik tombol / interaksi UI umum */
    public void playClick() {
        play(sfxClick);
    }

    /** Membuka popup/detail kartu */
    public void playCardPopup() {
        play(sfxCardPopup);
    }

    /** Menekan tombol pull gacha */
    public void playGachaButton() {
        play(sfxGachaButton);
    }

    /** Flip animasi kartu gacha */
    public void playGachaFlip() {
        play(sfxGachaFlip);
    }

    /** Serangan biasa (HIT) */
    public void playNormalHit() {
        play(sfxNormalHit);
    }

    /** Serangan kritis (CRITICAL) */
    public void playCriticalHit() {
        play(sfxCriticalHit);
    }

    /** Serangan meleset / di-block (MISS / BLOCKED) */
    public void playHitMiss() {
        play(sfxHitMiss);
    }

    /** Kartu dihancurkan / mati */
    public void playCardDied() {
        play(sfxCardDied);
    }

    /** Kartu ditimpa/diganti di arena */
    public void playCardReplaced() {
        play(sfxCardReplaced);
    }

    /** Efek buff/heal terpicu */
    public void playBuffEffect() {
        play(sfxBuffEffect);
    }

    /** Ledakan (Fork Bomb, dll) */
    public void playBomb() {
        play(sfxBomb);
    }

    /** Shield / Vanguard / efek block aktif */
    public void playShield() {
        play(sfxShield);
    }

    private void play(Sound sound) {
        if (sound != null) sound.play(sfxVolume);
    }

    // =========================================================
    //  DISPOSE
    // =========================================================
    public void dispose() {
        if (bgmMenu != null)      bgmMenu.dispose();
        if (bgmSysadmin != null)  bgmSysadmin.dispose();
        if (bgmOmega != null)     bgmOmega.dispose();

        if (sfxNormalHit != null)    sfxNormalHit.dispose();
        if (sfxCriticalHit != null)  sfxCriticalHit.dispose();
        if (sfxHitMiss != null)      sfxHitMiss.dispose();
        if (sfxCardDied != null)     sfxCardDied.dispose();
        if (sfxCardReplaced != null) sfxCardReplaced.dispose();
        if (sfxBuffEffect != null)   sfxBuffEffect.dispose();
        if (sfxBomb != null)         sfxBomb.dispose();
        if (sfxShield != null)       sfxShield.dispose();
        if (sfxClick != null)        sfxClick.dispose();
        if (sfxCardPopup != null)    sfxCardPopup.dispose();
        if (sfxGachaButton != null)  sfxGachaButton.dispose();
        if (sfxGachaFlip != null)    sfxGachaFlip.dispose();

        instance = null;
    }
}
