--
-- PostgreSQL database dump
--

\restrict QeMCJhmH1RX0mEJDiQRTCFvwbUyK1wCVUPPLdtabODd2sx1LCI2cmIz5jaPhuUq

-- Dumped from database version 18.2
-- Dumped by pg_dump version 18.2

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: master_cards; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.master_cards (
    atk integer,
    cost integer NOT NULL,
    effect_value integer,
    hp integer,
    id character varying(50) NOT NULL,
    description character varying(500),
    effect_type character varying(255),
    faction character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    type character varying(255) NOT NULL,
    valid_lane character varying(255)
);


ALTER TABLE public.master_cards OWNER TO postgres;

--
-- Name: players; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.players (
    id character varying(36) NOT NULL,
    username character varying(100) NOT NULL,
    email character varying(150) NOT NULL,
    password character varying(255) NOT NULL,
    omega_collection text,
    omega_deck text,
    sysadmin_collection text,
    sysadmin_deck text,
    coins integer DEFAULT 900 NOT NULL,
    max_level_omega integer DEFAULT 1 NOT NULL,
    max_level_sysadmin integer DEFAULT 1 NOT NULL
);


ALTER TABLE public.players OWNER TO postgres;

--
-- Data for Name: master_cards; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.master_cards (atk, cost, effect_value, hp, id, description, effect_type, faction, name, type, valid_lane) FROM stdin;
0	3	\N	8	prog_01	Vanguard (PASSIVE): Musuh di lane kosong sebelahnya dipaksa menyerang kartu ini secara menyamping.	\N	SYSADMIN	Firewall Golem	PROGRAM	Localhost
2	3	\N	4	prog_02	System Restore (PASSIVE): Pulihkan 1 HP Program kawan di sebelahnya tiap akhir giliran.	\N	SYSADMIN	Anti-Virus Paladin	PROGRAM	Localhost
3	4	\N	5	prog_03	Ring 0 Privilege (PASSIVE): Kebal dari efek hancur instan kartu Script musuh.	\N	SYSADMIN	Kernel Guardian	PROGRAM	Localhost
0	2	\N	6	prog_04	Thread Sync (EXECUTE): Kunci 1 Program musuh di depan agar tak bisa serang giliran ini.	\N	SYSADMIN	Mutex Lock	PROGRAM	Localhost
2	2	\N	2	malw_01	Deep Infection (PASSIVE): Serangan mengabaikan efek Vanguard musuh.	\N	OMEGA	Rootkit Worm	MALWARE	Localhost
3	3	\N	3	malw_02	Corrupt Boot (EXECUTE): Beri 1 Damage langsung ke HP Sysadmin (Bypass).	\N	OMEGA	Boot Sector Virus	MALWARE	Localhost
0	2	\N	4	malw_03	Countdown (PASSIVE): Hancur di akhir giliran ke-2 & beri 6 Damage ke depan.	\N	OMEGA	Logic Bomb	MALWARE	Localhost
2	3	\N	3	malw_04	Sudo Access (PASSIVE): +1 ATK permanen tiap ada Program Sysadmin yang hancur.	\N	OMEGA	Privilege Escalator	MALWARE	Localhost
1	2	\N	3	prog_05	Overclock (EXECUTE): Dapatkan +1 RAM ekstra giliran ini.	\N	SYSADMIN	Data Miner	PROGRAM	Cloud Storage
2	4	\N	5	prog_06	Reroute Traffic (EXECUTE): Tukar posisi dengan Program kawan di lane sebelah.	\N	SYSADMIN	Load Balancer	PROGRAM	Cloud Storage
1	3	\N	4	prog_07	Redundancy (PASSIVE): Pulihkan 2 HP Sysadmin jika Program kawan di sebelahnya hancur.	\N	SYSADMIN	Backup Server	PROGRAM	Cloud Storage
1	1	\N	2	prog_08	Preemption (EXECUTE): Hilangkan kemampuan EXECUTE 1 musuh untuk giliran depan.	\N	SYSADMIN	Interrupt Handler	PROGRAM	Cloud Storage
2	2	\N	1	malw_05	Infiltrate (PASSIVE): Serangan Bypass (langsung ke HP Sysadmin).	\N	OMEGA	Spyware Wasp	MALWARE	Cloud Storage
1	3	\N	4	malw_06	Resource Theft (PASSIVE): Awal giliran, curi 1 max RAM Sysadmin.	\N	OMEGA	Crypto-Jacker	MALWARE	Cloud Storage
1	2	\N	3	malw_07	Bandwidth Theft (EXECUTE): Paksa musuh buang (discard) 1 kartu Script secara acak.	\N	OMEGA	Data Exfiltrator	MALWARE	Cloud Storage
2	3	\N	4	malw_08	Ghost Process (PASSIVE): Malware kawan di lane sebelah kebal target Script musuh.	\N	OMEGA	Shadow Instance	MALWARE	Cloud Storage
1	2	\N	4	prog_09	Signature Detection (PASSIVE): Beri 1 Damage tiap ada Malware baru ditaruh di lane ini.	\N	SYSADMIN	Intrusion Detection System	PROGRAM	DMZ
1	3	\N	5	prog_10	Traffic Filter (PASSIVE): Kurangi damage yang diterima sebesar 1 poin.	\N	SYSADMIN	Reverse Proxy Shield	PROGRAM	DMZ
2	3	\N	4	prog_11	HTTP Filter (PASSIVE): Malware musuh di lane ini biayanya +1 RAM.	\N	SYSADMIN	Web App Firewall	PROGRAM	DMZ
3	3	\N	3	prog_12	Vulnerability Check (EXECUTE): Beri 1 Damage. Jika musuh mati, draw 1 kartu.	\N	SYSADMIN	Port Scanner	PROGRAM	DMZ
3	3	\N	2	malw_09	Flood Network (EXECUTE): Beri 1 Damage ke SEMUA Program Sysadmin.	\N	OMEGA	DDoS Swarm	MALWARE	DMZ
2	3	\N	3	malw_10	Data Breach (PASSIVE): +1 RAM giliran depan tiap kali menghancurkan musuh.	\N	OMEGA	SQLi Payload	MALWARE	DMZ
2	2	\N	2	malw_11	Session Hijack (EXECUTE): Paksa Program musuh di depan serang HP Sysadmin 1 Damage.	\N	OMEGA	Cross-Site Scripter	MALWARE	DMZ
4	4	\N	2	malw_12	Oversized Packet (PASSIVE): Sisa damage setelah musuh mati tembus ke HP Sysadmin.	\N	OMEGA	Ping of Death	MALWARE	DMZ
0	2	\N	4	prog_13	Entrapment (PASSIVE): Stun musuh 2 giliran jika kartu ini dihancurkan.	\N	SYSADMIN	Honeypot Decoy	PROGRAM	Dark Node
2	3	\N	3	prog_14	Ping Sweep (EXECUTE): Beri 2 Damage ke target Malware di lane mana saja.	\N	SYSADMIN	Traceroute Sentinel	PROGRAM	Dark Node
3	4	\N	4	prog_15	Active Defense (PASSIVE): Beri 1 Damage ke Malware baru di lane ini.	\N	SYSADMIN	Threat Hunter	PROGRAM	Dark Node
0	2	\N	5	prog_16	Isolation (PASSIVE): Malware yang menyerang kartu ini kehilangan efek Pasif.	\N	SYSADMIN	Sandbox Environment	PROGRAM	Dark Node
3	4	\N	5	malw_13	Encrypt (EXECUTE): Stun Program musuh di depan selama 1 giliran.	\N	OMEGA	Ransomware Beast	MALWARE	Dark Node
2	3	\N	3	malw_14	Backdoor Breach (PASSIVE): Saat hancur, munculkan "Worm Token" (1 ATK/1 HP) di sini.	\N	OMEGA	Trojan Knight	MALWARE	Dark Node
1	4	\N	6	malw_15	Execute Order (EXECUTE): +1 ATK untuk semua Malware kawan giliran ini.	\N	OMEGA	C2 Server	MALWARE	Dark Node
2	3	\N	3	malw_16	Mutating Code (PASSIVE): Pulihkan 1 HP di awal giliran (jika HP tidak penuh).	\N	OMEGA	Polymorphic Virus	MALWARE	Dark Node
1	1	\N	2	prog_17	Data Intercept (EXECUTE): Intip kartu teratas deck musuh. Jika Script, +1 ATK permanen.	\N	SYSADMIN	Packet Sniffer Hound	PROGRAM	ANY_LANE
1	2	\N	3	prog_18	Remote Hotfix (PASSIVE): Saat ditaruh, pulihkan 2 HP 1 Program kawan (bebas lane).	\N	SYSADMIN	Emergency Patch Unit	PROGRAM	ANY_LANE
0	2	\N	5	prog_19	Redirection (PASSIVE): Penyerang kartu ini kena debuff -1 ATK giliran depan.	\N	SYSADMIN	Mobile Proxy	PROGRAM	ANY_LANE
3	4	\N	4	prog_20	Admin Command (EXECUTE): Pilih 1 Program kawan: dapat +2 ATK & +1 HP giliran ini.	\N	SYSADMIN	System Admin Avatar	PROGRAM	ANY_LANE
1	1	\N	2	malw_17	Distributed Power (PASSIVE): +1 ATK per Botnet Node kawan di papan.	\N	OMEGA	Botnet Node	MALWARE	ANY_LANE
1	1	\N	1	malw_18	Pop-up (PASSIVE): Draw 1 kartu tambahan tiap kali serang HP Sysadmin.	\N	OMEGA	Adware Drone	MALWARE	ANY_LANE
2	2	\N	2	malw_19	Scan Vulnerability (EXECUTE): Intip 2 kartu atas deck musuh, buang 1 ke discard.	\N	OMEGA	Zero-Day Scout	MALWARE	ANY_LANE
3	4	\N	3	malw_20	Persistence (PASSIVE): Saat hancur, kembali ke tangan tapi RAM Cost naik +1.	\N	OMEGA	Advanced Persistent Threat	MALWARE	ANY_LANE
0	2	\N	0	scpt_01	Pilih 1 Program kawan di lane mana saja: Dapat +2 HP & +1 ATK permanen.	\N	SYSADMIN	System Patch	SCRIPT	ANY_LANE
0	1	\N	0	scpt_02	Beri 2 Damage langsung ke 1 Malware target.	\N	SYSADMIN	Ping Request	SCRIPT	ANY_LANE
0	2	\N	0	scpt_03	Hapus semua efek negatif atau Stun dari semua Program kawan.	\N	SYSADMIN	Clear Cache	SCRIPT	ANY_LANE
0	3	\N	0	scpt_04	Tukar tempo giliran ini untuk mengisi resource: Draw 2 kartu ekstra.	\N	SYSADMIN	Deep Packet Inspection	SCRIPT	ANY_LANE
0	3	\N	0	scpt_05	Hancurkan instan 1 Program musuh yang bersisa HP 3 atau kurang.	\N	OMEGA	Zero-Day Exploit	SCRIPT	ANY_LANE
0	2	\N	0	scpt_06	Paksa Sysadmin membuang (discard) 1 kartu secara acak dari tangannya.	\N	OMEGA	Phishing Campaign	SCRIPT	ANY_LANE
0	4	\N	0	scpt_07	Beri 1 Damage ke SEMUA musuh. Dapatkan +1 RAM per musuh yang mati.	\N	OMEGA	Fork Bomb	SCRIPT	ANY_LANE
0	2	\N	0	scpt_08	Stun 1 Program musuh (Tidak bisa Attack/EXECUTE giliran depan).	\N	OMEGA	Man-in-the-Middle	SCRIPT	ANY_LANE
\.


--
-- Data for Name: players; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.players (id, username, email, password, omega_collection, omega_deck, sysadmin_collection, sysadmin_deck, coins, max_level_omega, max_level_sysadmin) FROM stdin;
96994827-78dc-49e4-980f-e76971895c32	Rjoker	zhafarrelkadarusman812@gmail.com	$2a$10$/bHv...JLgpHtL0BSCPz7OlC46dfYFk59CxZKIKdvWOxetHf54GQm					900	1	1
ca02895a-8003-4be9-b564-0f2c1c802923	joker	rjoker@gmail.com	$2a$10$B1MQM/NPAS.EpMDNx9rs8uWVFVAlZk6oHcbN6UuIXQ.ueKrdl11oW					900	1	1
f6e2b90b-f233-4764-abeb-58e06bc2f71f	test	test@test.com	$2a$10$Cs/97/jF/hjC1iG81rMKCuVQk16yH2dfFZsU5WDuT/HjjnD0fnmR2					900	1	1
588f1747-b13a-4868-acbc-fc446818cb67	jokowigger	jokowigger@jigsaw.com	$2a$10$fb3wHCXQowDUKwwfV6QnZeryov74yv4qrOdR/.6/nnsOhh9PV3DeW					900	1	1
fea2492c-e637-448f-be51-6d519e3b3a78	prabjo	jobsky@jigsaw.com	$2a$10$Af7CJPcFefDmq1wqDuA69uE3ePQppruLC1nJXnvXMv9Sop5O2FCIa					900	1	1
52106c39-7ffc-4ee5-a91e-974529225a08	asd	prabjos@jigsaw.com	$2a$10$oXIxehnLXXYdhhLV32ae7e2OoyBy7n2P/6bDwYgXgEqhMytzUo.RK					900	1	1
267b2390-73e0-419d-adef-f4dad18a3512	wes	lipa@gmail.com	$2a$10$Pklq0W4IAJONrOtOXUxTA.clnTu996HkCkCcprhecJtEaTJ/T6Gs2					900	1	1
f7194d1b-5694-4b02-aed0-99fe02d8e29e	sda	jokjo@jigsaw.com	$2a$10$PIDKVfjBycTcsvR7SSVdvu4NMkbYAsyLjyRqoWvvgjQnLS16MOzzG					900	1	1
0ed27464-3a9a-43c0-8ef7-dfb3f5167b53	edd	hafw@gmail.com	$2a$10$1PWljZAokC8RmXIUA7hVc.RU3JJKjvYCKGF0Yf4N6QSpOKhs45p92					900	1	1
6e39612b-d60a-4626-8627-b78f95447f4b	jogg	joggowis@jigsaw.com	$2a$10$Ky/OP3AxBA3jOO2tMJ.lbep66HCsTlzQ9HygvYRBX7BuEeep9rg4K					900	1	1
01fe5294-1800-4142-a89f-d8517c598725	sd	sdad@gmail.com	$2a$10$pGZVBIU0wK.hDLtsKMOHzuKhgEXHMIMje6G7obcGQuubMRRdd6xTy					900	1	1
fcf08baf-ce11-420b-9050-83796f3d5ba2	yahud	yahuditore@gmail.com	$2a$10$z1Qw.NIvKH3QSCS.I7qZW.L.MSxzXU.fs0kxgG3eHZo0/f7eFcOSm					900	1	1
8a0cd0f6-5e4c-4f9a-95e6-ed8af7c2f3a9	sasd	noobl1@gmail.com	$2a$10$UFHuhzd7I5f6PcslvRjgrObckphuSOWHj/oGd8GAH6Ahyliaq1HuK					900	1	1
\.


--
-- Name: master_cards master_cards_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.master_cards
    ADD CONSTRAINT master_cards_pkey PRIMARY KEY (id);


--
-- Name: players players_email_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.players
    ADD CONSTRAINT players_email_key UNIQUE (email);


--
-- Name: players players_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.players
    ADD CONSTRAINT players_pkey PRIMARY KEY (id);


--
-- Name: players players_username_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.players
    ADD CONSTRAINT players_username_key UNIQUE (username);


--
-- PostgreSQL database dump complete
--

\unrestrict QeMCJhmH1RX0mEJDiQRTCFvwbUyK1wCVUPPLdtabODd2sx1LCI2cmIz5jaPhuUq

