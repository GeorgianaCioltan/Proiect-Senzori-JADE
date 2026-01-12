🏭 JADE Multi-Agent Sensor System
Un sistem distribuit bazat pe agenți inteligenți (JADE) pentru monitorizarea senzorilor industriali, integrat cu un asistent Python (FastAPI + Pydantic) pentru validarea avansată a datelor și analiza statistică.

📋 Descriere
Acest proiect simulează un mediu IoT industrial unde agenții inteligenți monitorizează parametri critici (Presiune, Temperatură, Umiditate). Sistemul utilizează o arhitectură hibridă:

Java (JADE Framework): Gestionează agenții, comunicarea FIPA-ACL, descoperirea serviciilor (DF) și interfața grafică (GUI).

Python (Backend): Funcționează ca un serviciu de analiză, validând datele primite (ex: detectează erori de senzor) și generând rapoarte.

✨ Funcționalități Cheie
Agenți Multipli: Minim 3 agenți senzor (press1, temp1, hum1) și un agent coordonator (Controller).

Interfață Grafică (GUI): Dashboard pentru vizualizarea datelor în timp real și panou de control pentru simularea valorilor.

Protocol FIPA-ACL: Comunicare standardizată între agenți (INFORM, REQUEST).

Directory Facilitator (DF): Mecanism de descoperire dinamică a senzorilor ("Yellow Pages").

Validare cu Pydantic: Verificarea logicii de business (ex: presiunea nu poate fi negativă) printr-un serviciu extern Python.

Închidere Centralizată: Comandă de tip broadcast pentru oprirea curată a întregului ecosistem.

🛠️ Tehnologii Utilizate
Java 8+

JADE Framework (Java Agent Development Framework)

Python 3.x

FastAPI & Uvicorn (Server HTTP)

Pydantic v2 (Validare date)

🚀 Instalare și Rulare
1. Configurare Backend (Python)
Asigurați-vă că aveți Python instalat. Navigați în folderul scriptului Python și instalați dependențele:

Bash

cd python_assistant
pip install fastapi uvicorn pydantic
Pornire server:

Bash

uvicorn server_llm:app --reload
Serverul va rula la adresa: http://127.0.0.1:8000

2. Configurare Platforma JADE (Java)
Deschideți proiectul în IntelliJ IDEA sau Eclipse.

Adăugați bibliotecile JADE (jade.jar, commons-codec, etc.) în Build Path / Project Structure.

Asigurați-vă că serverul Python rulează în fundal.

Rulați clasa principală:

Class: ro.upb.sensors.agents.MainContainer

🖥️ Utilizare
Monitorizare: Odată pornită aplicația Java, veți vedea tabelul cu datele primite de la senzori.

Simulare: Folosiți fereastra "Sensors Dashboard" pentru a modifica valorile (ex: trageți slider-ul de presiune la o valoare negativă pentru a testa validarea).

Analiză: Apăsați butonul "Analyze (Python/LLM)" în Controller GUI. Verificați log-ul pentru răspunsul validat de Python.

Oprire: Apăsați "Shutdown system" pentru a opri toți agenții.

📸 Demo & Screenshots
(Aici poți pune link către video-ul demo sau imagini)

📄 Structura Proiectului
Proiect_SI/
├── src/
│   └── ro/upb/sensors/
│       ├── agents/       # Codul sursă al agenților (Controller, Sensor)
│       ├── gui/          # Interfețele grafice (Swing)
│       └── model/        # Clasele de model (SensorReading)
├── python_assistant/
│   └── server_llm.py     # Serverul FastAPI + Pydantic
└── lib/                  # Bibliotecile JADE
