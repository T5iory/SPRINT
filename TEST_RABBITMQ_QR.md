# TESTS RabbitMQ + QR Code patient — hataonao ireto

## Ny fizotran'ny raharaha (flow)
1. **Formulaire web** (`POST /patient/create`) → ny application web dia mitahiry ny patient
   ao amin'ny DB, dia **mandefa message JSON any amin'ny RabbitMQ**
   (exchange `patient.qr.exchange`, queue `qr.patient.queue`).
2. **RabbitMQ** dia mitahiry ilay message ary manome izany amin'ny consumer miheno azy.
3. **Programme autonome** `qr-worker` (tsy mila Tomcat) dia **miheno ny queue ao amin'ny
   RabbitMQ**, mamorona ny PNG QR code amin'ny ZXing, ary manoratra azy ao amin'ny
   dossier **`qrcodes/`** (`patient-<id>.png`).
4. Ny pejy details dia mampiseho ny sary eo amin'ny `/sprint1/qrcodes/patient-<id>.png`.

Message alefa (JSON) :
```json
{"patientId":5,"nom":"TestRabbit2","prenom":"MQ","cin":"999123456790",
 "qrUrl":"http://172.20.10.11:8080/sprint1/patient/qr-details?id=5","fileName":"patient-5.png"}
```

---

## 0. Alefaso ny RabbitMQ (efa installé amin'ny Docker teto)
```bash
docker ps --filter name=rabbitmq-sprint          # raha tsy mandeha:
docker start rabbitmq-sprint                      # na apetraka vaovao:
docker run -d --name rabbitmq-sprint --restart unless-stopped \
  -p 5672:5672 -p 15672:15672 rabbitmq:3-management-alpine
docker exec rabbitmq-sprint rabbitmq-diagnostics -q ping   # Ping succeeded = OK
```
Interface de gestion : http://localhost:15672 (identifiants `guest` / `guest`).
Port RabbitMQ : `5672`.

## 1. Alefaso ny programme autonome qr-worker (terminal 1 — aza akatona)
```bash
cd "/home/tsiory/ITU/L2/S4/WEB DYNAMIQUE/SPRINT"
./qr-worker/run.sh
```
Tokony ho hitanao :
```
[QR-WORKER] Connecte a RabbitMQ localhost:5672, ecoute la queue 'qr.patient.queue'
[QR-WORKER] Dossier de sortie qrcodes : .../tomcat/webapps/sprint1/qrcodes
[QR-WORKER] En attente de messages...
```

## 2. Deploy sy alefaso ny Tomcat (terminal 2)
```bash
cd "/home/tsiory/ITU/L2/S4/WEB DYNAMIQUE/SPRINT"
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
./script.sh
# ZAVA-DEHIBE: rehefa avy eo dia RESTART Tomcat (shutdown puis startup),
# raha tsy izany ny classes taloha no mbola ampiasainy:
$TOMCAT_HOME/bin/shutdown.sh
$TOMCAT_HOME/bin/startup.sh
```
(`TOMCAT_HOME=/home/tsiory/Bureau/programmation/JSP/tomcat/tomcat` raha tsy efa vita ilay variable.)

---

## TEST A — Ny tena formulaire (le test principal)
1. Sokafy http://localhost:8080/sprint1/login → connexion `medecin` / `medecin123`.
2. `Ajouter un patient` → fenoy ny formulaire (CIN vaovao, tsy mbola nisy) → `Enregistrer`.
3. **Hita eo amin'ny terminal 1 (worker)** :
   `[QR-WORKER] OK patient=<id> qrcode=.../qrcodes/patient-<id>.png contenu=http://.../patient/qr-details?id=<id>`
4. **Hita ao amin'ny dossier** :
   ```bash
   ls .../tomcat/webapps/sprint1/qrcodes/      # patient-<id>.png tonga vaovao
   ls test/WEB-INF/qrcodes/                    # copie ao ihany koa
   ```
5. Ny pejy details dia mampiseho ny QR code (raha tara 1–2 segondra, refresh).
6. **Scanio amin'ny téléphone** ilay QR : tokony hisokatra ny
   `/sprint1/patient/qr-details?id=<id>` ary hiseho ny mombamomba ilay patient vaovao.
7. Ao amin'ny http://localhost:15672 → `Queues` : `qr.patient.queue` = **0 message,
   1 consumer** (ny worker).

✅ Réussi raha mandeha ny 3→7 rehetra miaraka.

## TEST B — Ny worker irery, tsy amin'ny formulaire
```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
java -cp "qr-worker/build/classes:qr-worker/lib/*" qrworker.TestProducerMain 999 \
  "http://localhost:8080/sprint1/patient/qr-details?id=999"
```
Tokony hiseho ao amin'ny terminal 1 : `[QR-WORKER] OK patient=999 ...`
ary `qrcodes/patient-999.png` dia misy (sorao avy eo : `rm .../qrcodes/patient-999.png`).
→ Manamarina fa ny worker irery no mamorona ny QR, fa tsy ny web.

## TEST C — Ny découplage (message miandry ao RabbitMQ)
1. Akatony amin'ny `Ctrl+C` ny worker (terminal 1).
2. Mamorona patient vaovao amin'ny formulaire.
   → Tsy misy fichier vaovao ao amin'ny `qrcodes/`, ary ao amin'ny
   http://localhost:15672 ny queue dia manana **1 message** (miandry).
3. Avereno alefa ny `./qr-worker/run.sh` → tonga ho azy ny fichier
   `patient-<id>.png` **tsy mila mamorona indray ny patient**.
→ Izany no manamarina fa RabbitMQ no mampifandray azy ireo.

## TEST D — RabbitMQ maty (gestion d'erreur)
1. `docker stop rabbitmq-sprint`
2. Mamorona patient amin'ny formulaire → ny patient **voatahiry ihany ao amin'ny DB**,
   fa ny pejy dia manoratra hoe « RabbitMQ indisponible... ».
3. `docker start rabbitmq-sprint` manaraka ny worker → manohy miasa ny rehetra.

---

## Fichier sy code novaina / novoronina
| Fichier | Asany |
|---|---|
| `test/src/.../service/QrMessageProducer.java` | **Vaovao** — mandefa message JSON any amin'ny RabbitMQ rehefa mamorona patient |
| `test/src/.../controller/PatientController.java` | `create`/`update` dia mampiseho message RabbitMQ fotsiny izao; tsy mamorona QR intsony ny web |
| `test/src/.../service/QrCodeService.java` | Ankehitriny manome ny anarana/URL an'ny fichier fotsiny (`patient-<id>.png`) |
| `qr-worker/src/qrworker/QrWorkerMain.java` | **Vaovao** — programme autonome miheno RabbitMQ, mamorona PNG ZXing → `qrcodes/` |
| `qr-worker/src/qrworker/TestProducerMain.java` | **Vaovao** — producteur de test (TEST B) |
| `qr-worker/build.sh`, `qr-worker/run.sh`, `qr-worker/lib/` | Compilation sy fanombohana ny worker, jars `amqp-client`, `slf4j`, `zxing` |
| `test/WEB-INF/lib/amqp-client-5.18.0.jar`, `slf4j-*.jar` | Ny client RabbitMQ ho an'ny webapp (copié any amin'ny Tomcat amin'ny `./script.sh`) |
| `test/WEB-INF/views/patient/details.jsp` | Fanamarihana kely milaza fa ny worker no mamorona ny QR |

Configuration (variable d'environnement, raha ilaina) :
`RABBIT_HOST`, `RABBIT_PORT`, `RABBIT_USER`, `RABBIT_PASSWORD`,
`QR_OUTPUT_DIR` (par défaut dossier `qrcodes/` an'ny webapp déployée),
`QR_MIRROR_DIR` (par défaut `test/WEB-INF/qrcodes`).

## Olana mety ho hita
- **« QR efa misy taloha ny worker »** : Tomcat mbola mampiasa classes taloha → restart Tomcat taorian'ny `./script.sh`.
- **Queue 0 consumer ao amin'ny 15672** : ny worker tsy mandeha → avereno alefa ny `./qr-worker/run.sh`.
- **`UnsupportedClassVersionError`** : mila Java 17 (`export JAVA_HOME=...` aloha, ny `java` par défaut dia 8).
