# Política de Privacidade — SmokeCurve

**Data de Vigência:** 27 de dezembro de 2026  
**Editor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contato de Suporte:** maanindersinghsidhu@gmail.com  
**URL da Política Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. Arquitetura Local-First
O SmokeCurve opera offline por padrão. Seus planos de assado, pontos de verificação de sonda, lotes de cura e perfis de defumador são armazenados localmente no seu dispositivo usando Android Room e DataStore Preferences. Nenhuma conta ou conexão com a internet é exigida.

## 2. Sincronização em Nuvem e Autenticação Opcional (Pro)
Se você optar por entrar com o Google nas Configurações para habilitar a sincronização Pro:
- A autenticação usa o Google Credential Manager e uma instância isolada do Firebase Authentication (`smoke-curve-ainer`).
- Seus registros de assado e lotes de cura salvos ficam sob seu ID de usuário privado (`/users/{uid}/...`) no Cloud Firestore e não podem ser lidos por outros usuários.
- Você pode sair a qualquer momento ou solicitar a exclusão de dados em nossa página de exclusão (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`).

## 3. Análise IA de Crosta & Estagnação Opcional (Pro)
Quando você toca explicitamente em **Analisar Estagnação & Crosta**, o SmokeCurve envia os dados de telemetria inseridos e qualquer foto selecionada via Seletor de Fotos do Android para o Google Gemini (`gemini-2.5-flash`) através do Firebase AI Logic estritamente para retornar sua recomendação. Fotos nunca são escaneadas em segundo plano.

## 4. Permissões e Faturamento
- `POST_NOTIFICATIONS`: Solicitado apenas quando você ativa a notificação persistente de assado ao vivo.
- `INTERNET`: Usado exclusivamente para o Google Play Billing opcional, sincronização em nuvem opcional e análise de IA opcional.
- Os pagamentos são processados com segurança pelo Google Play Billing; a Northfield Software LTD nunca recebe nem armazena números de cartões de crédito.

## 5. Contato
Dúvidas ou solicitações de exclusão de dados: **maanindersinghsidhu@gmail.com**
