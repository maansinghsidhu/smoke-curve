# SmokeCurve — Cronograma de Churrasco, Curva de Estagnação & Lab de Cura por Equilíbrio

**SmokeCurve** (`com.northfield.smokecurve`) é uma bancada Android independente de hardware e sem consumo de bateria para mestres churrasqueiros e cuteleiros de charcutaria. Planeje de trás para frente a partir do horário do jantar com uma curva térmica interativa de eixo duplo, calcule curas seguras pelo USDA e harmonize madeiras de defumagem sem quedas de Bluetooth.

## Principais Recursos
- **Cronograma de Churrasco Planejado**: Insira peso do corte, tipo de defumador (Offset, Pellet, Kamado, Kettle/WSM), temp do pit (`225°F–300°F`), método de embrulho e horário de serviço para calcular marcos de fornalha, carne na grelha, estagnação, embrulho, retirada e descanso.
- **Gráfico de Curva Térmica Interativa**: Arraste alças de temperatura e ponto de embrulho diretamente na curva para ver o tempo de estagnação atualizar em tempo real.
- **Lab de Cura por Equilíbrio**: Calcule % de sal Kosher, % de açúcar, Cura #1 / #2 (`Peso_g * 0.0025` para o teto USDA de 156 ppm de nitrito) e dias mínimos de cura.
- **Matriz de Harmonização de Madeiras**: Filtre carvalho, nogueira americana, mesquite, pacana, cerejeira, macieira e amieiro por proteína com pontuações de intensidade.
- **Superpoderes Nativos Android**: Notificação persistente de etapa de assado e widget Jetpack Glance de contagem regressiva.
- **Pro Pitmaster Lab (Google Play Billing v8)**:
  - **Assessor IA de Crosta & Estagnação** (`gemini-2.5-flash` via Firebase AI Logic) para diagnósticos fotográficos de crosta e temperatura.
  - **Sincronização em Nuvem Multi-Dispositivo** via Google Credential Manager e Firebase Auth / Cloud Firestore.
  - **Relatório PDF de Assado** com curva térmica embutida.

## Privacidade e Garantia Local-First
O planejamento principal, matemática de curvas, cálculos de cura e exportações CSV/JSON funcionam **100% offline sem login obrigatório e sem anúncios**. Sincronização em nuvem e IA são estritamente opcionais. Veja [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md).
