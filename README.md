# FyreBlack Monitor

Aplicativo Android pessoal do Gerson, para instalar só no POCO X6 Pro 5G dele, sem loja.

## Versão 1.28 (2026-12-16)

Atualização pelo próprio aplicativo: checa `version.json` no repositório público `agersonr/fyreblack-monitor` ao abrir e pelo botão nas configurações, baixa o APK do GitHub e abre o instalador do Android (confirmação final do usuário). A chave de assinatura fica fora do repositório.

## Versão 1.27 (2026-12-16)

Reescanear com retorno visual: ao tocar em Escanear redes de novo, a lista antiga é limpa, o botão mostra "Escaneando..." desabilitado, o resultado novo entra com horário no status e, se o aviso do sistema não chegar em 4 segundos, o resultado é mostrado mesmo assim.

## Versão 1.26 (2026-12-16)

Toque numa rede do scanner abre os detalhes completos (SSID, BSSID, sinal, banda/canal, frequência, largura do canal, segurança, distância estimada e capacidades; na rede conectada, IP, gateway e DNS) com campo de senha e botão Conectar via `WifiNetworkSpecifier` (janela de confirmação do sistema; senha não é guardada). Senhas salvas continuam ilegíveis para aplicativos comuns, como explicado ao Gerson antes de implementar.

## Versão 1.25 (2026-12-16)

Correção do scanner vazio: faltava a permissão de localização precisa no Android 13+ (estava limitada ao Android 12), que o HyperOS exige para revelar redes e o nome da rede conectada. Agora ela é declarada sem limite, pedida ao tocar em Escanear redes (com explicação de uso) e o escaneamento continua sozinho após a concessão; se a localização do celular estiver desligada, o cartão avisa.

## Versão 1.24 (2026-12-16)

Scanner de redes Wi-Fi na aba Wi-Fi: botão Escanear redes, lista ordenada por sinal (nome, dBm colorido, banda, canal, segurança, barra de força e marca da rede conectada) e sugestão de canal menos congestionado em 2,4 GHz (entre 1/6/11) e 5 GHz, ponderando força e sobreposição das redes vizinhas. Aviso quando o Android limita escaneamentos seguidos.

## Versão 1.23 (2026-12-16)

Navegação inferior fixa (opção 3 dos mockups apresentados, escolhida pelo Gerson): as 5 abas (Temp., Bateria, Wi-Fi, Apps, Rede) ficam sempre visíveis embaixo, com ícone e nome, sem precisar arrastar para o lado. A aba ativa ganha destaque laranja em degradê.

## Versão 1.22 (2026-12-16)

Registro do último teste virou um cartão **ÚLTIMO TESTE** igual ao cartão de testes (horário, gateway, pings, perda, jitter, download e upload), abaixo dos botões, a pedido do Gerson. Valores salvos estruturados e recarregados ao abrir; o cartão só aparece depois do primeiro teste concluído nesta versão. Teste dele: download 47,3 Mbps, upload 102,2 Mbps.

## Versão 1.21 (2026-12-16)

Ao iniciar novo teste de rede, os resultados anteriores são apagados da tela (voltam para "--") para não confundir com os novos, e o último teste concluído fica registrado embaixo do cartão (horário, ping, perda, download e upload), salvo entre aberturas do aplicativo. Na foto dele: ping roteador 13,9 ms, internet 12,8 ms, perda 0%, jitter 3,1 ms, download 36,9 Mbps, upload 65,6 Mbps.

## Versão 1.20 (2026-12-16)

Barra de progresso com percentual no teste de rede, a pedido do Gerson: animação por etapa (ping roteador 0-10%, ping internet 10-20%, download 20-65%, upload 65-100% com progresso real dos bytes) e descrição rápida do que está sendo medido em cada etapa. Na foto dele, gateway 192.168.101.1 e ping do roteador 11,8 ms.

## Versão 1.19 (2026-12-16)

Nova aba **Rede** (barra de abas rolável): gateway detectado, ping do roteador e da internet (1.1.1.1, 5 pacotes) com perda e jitter, download (25 MB) e upload (10 MB) pelos servidores de teste da Cloudflare, botões "Iniciar teste completo" e "Só ping", aviso de uso de ~35 MB. Permissão INTERNET adicionada. Endpoints conferidos fora do aparelho.

## Versão 1.18 (2026-12-16)

Foto dos recentes do Gerson: Gerenciador de Arquivos continuava nos recentes após o Fechar e fora da lista; diagnóstico mostrou "Busca: 34 aplicativos". Explicado que cartão nos recentes não é processo rodando e que aplicativo do sistema pode ignorar `killBackgroundProcesses`. Linhas de aplicativos do sistema agora ganham o selo "sistema" e a nota do cartão avisa que fechar não remove o cartão dos recentes.

## Versão 1.17 (2026-12-16)

Gerson desconfiou de lista genérica porque os mesmos aplicativos voltavam ao reabrir o monitor, com horários diferentes. Verificado: não há nome de aplicativo fixo no código; os horários são os últimos eventos reais (Gerenciador/Play/Galeria mudavam porque ele os usava para instalar). O retorno dos fechados era porque o registro de fechados vivia só na sessão — agora é salvo e persiste ao reabrir o monitor, até o aplicativo ser aberto de novo. Adicionada linha de diagnóstico da busca (quantos aplicativos as estatísticas enxergam e quantos são do usuário) para fechar o caso do WhatsApp fora da lista.

## Versão 1.16 (2026-12-16)

Detecção de ativos ampliada de novo (só apareciam 5 aplicativos do sistema; WhatsApp aberto fora da lista): eventos de serviço em primeiro plano também contam como aplicativo vivo e as estatísticas usam `queryAndAggregateUsageStats`. Na foto dele, cache somado da lista era 7,79 GB (Play Store 5,80 GB, Galeria 1,77 GB). Pendente confirmar se WhatsApp/Instagram são aplicativos duplos ou se tinham sido fechados pelo monitor na mesma sessão.

## Versão 1.15 (2026-12-16)

Lista de ativos mais completa (Gerson notou Instagram/WhatsApp abertos fora da lista): janela ampliada de 3 para 6 horas, combinação dos eventos de primeiro plano com as estatísticas de uso (último uso/visibilidade), limite de 10 para 20 itens e aplicativos do usuário antes dos do sistema na ordenação.

## Versão 1.14 (2026-12-16)

Tamanho do cache na lista de ativos (escolha do Gerson entre as opções apresentadas; limpar cache de outros aplicativos é bloqueado pelo Android para aplicativos comuns): cada linha mostra "cache X MB" ao lado do horário e o cartão mostra o cache somado da lista. Leitura via `StorageStatsManager` com a permissão de uso já liberada, relida no máximo uma vez por minuto e ao tocar em atualizar.

## Versão 1.13 (2026-12-16)

Correção: o botão Fechar todos não fazia nada porque a lista de pacotes exibidos nunca era preenchida (duas edições não tinham entrado no código). Agora `currentActivePackages` é limpa e preenchida a cada atualização da lista de ativos.

## Versão 1.12 (2026-12-16)

Botão **Fechar todos** no cartão Ativos recentemente, com a confirmação que o Gerson sugeriu: abre a lista dos aplicativos com caixas de seleção (todos marcados, com ícone) para desmarcar os que não quer fechar; "Fechar selecionados" fecha os marcados, verifica após 2 segundos, retira os fechados da lista e avisa quantos fecharam e quantos voltaram.

## Versão 1.11 (2026-12-16)

Causa real da falha encontrada: o texto "Perto de 100% o celular..." tinha um `%` solto, que o Android interpreta como código de formatação ao montar a tela, derrubando o aplicativo ao abrir. Corrigido para `%%` nos três idiomas. Lição: todo `%` literal em strings precisa ser escapado.

## Versão 1.10 (2026-12-16)

Correção de falha contínua após a v1.9 no POCO do Gerson: leituras térmicas do sistema (`getCurrentThermalStatus`, `getThermalHeadroom`), registro de sensores de temperatura e atualização do cartão novo agora têm proteção contra exceções do aparelho, para uma leitura não suportada mostrar "Não informado" em vez de derrubar o aplicativo. Aguardando confirmação dele; se persistir, pedir foto do "Ver resumo" do relatório de falha.

## Versão 1.9 (2026-12-16)

Cartão **Outras temperaturas** na aba Temperatura: estado térmico do sistema (normal/leve/moderado/grave/crítico), uso do limite térmico em % (`getThermalHeadroom`), sensores de temperatura expostos pelo aparelho e todas as zonas térmicas/hwmon que o sistema deixar ler, da mais quente para a mais fria. A temperatura direta da CPU em °C continua bloqueada no POCO dele (zonas térmicas ilegíveis para aplicativos comuns), então esses são os indicadores oficiais mais próximos.

## Versão 1.8 (2026-12-16)

Cabeçalho refeito a pedido do Gerson (o nome FYREBLACK quebrava com o "K" sozinho): saiu o nome do topo, entrou o ícone do lobo frontal com juba de fogo (opção 1 de 4 apresentadas e escolhida por ele) à esquerda, "Monitor do Celular" ao lado e os botões atualizar/configurações do mesmo tamanho, alinhados. O mesmo lobo virou o ícone do aplicativo na tela inicial. Opções de ícone guardadas em `icon-options/`.

## Versão 1.7 (2026-12-16)

Botão de atualizar (↻) no cabeçalho, ao lado da engrenagem, a pedido do Gerson: relê temperatura, bateria, Wi-Fi e aplicativos na hora, com giro do ícone e aviso "Atualizado agora", sem precisar fechar o aplicativo.

## Versão 1.6 (2026-12-16)

Botão **Fechar** com verificação, como o Gerson sugeriu: ao clicar, o item mostra "Fechando..." por 2 segundos, o aplicativo confere se o programa voltou ao primeiro plano depois do clique e, se não voltou, retira o item da lista (ele só reaparece se for aberto de novo). Se voltou sozinho, avisa e sugere Forçar parada. A verificação é indireta, pelos eventos de uso, porque o Android não expõe os processos dos outros aplicativos.

## Versão 1.5 (2026-12-16)

Na aba Aplicativos, novo cartão **Ativos recentemente**: aplicativos que estiveram em primeiro plano nas últimas 3 horas (o Android não expõe a lista verdadeira de processos), cada um com botão **Fechar** (`killBackgroundProcesses`, encerra o processo em segundo plano; o sistema pode reabrir serviços) e **Forçar parada** (abre a página do aplicativo nas configurações, onde o usuário confirma a parada forçada). Também junta componentes com o mesmo nome (ex.: os dois "Configurações" do HyperOS) numa linha só no tempo de tela e nos recentes.

## Versão 1.4 (2026-12-16)

Nova aba **Aplicativos** (4ª aba): aplicativo em primeiro plano (com o último antes dele, quando o usuário está no próprio monitor), tempo de tela de hoje com os 8 aplicativos mais usados (ícone, tempo e barra) e os 8 abertos recentemente com horário do último uso. Usa a permissão de acesso ao uso (`PACKAGE_USAGE_STATS`), liberada manualmente pelo usuário; sem ela, a aba mostra a explicação e o botão que abre a tela de permissão. Atualiza a cada 5 segundos. Textos nos três idiomas.

## Versão 1.3 (2026-12-16)

Subtítulo só "Monitor do Celular" (saiu o "Pax • Ora et Labora", a pedido do Gerson). Engrenagem de configurações no canto superior direito: tema **Preto (FyreBlack)** ou **Branco** e idioma **Português, English ou Español**, com todos os textos traduzidos (arquivos `strings.xml` em `values`, `values-en` e `values-es`). A escolha fica salva no aparelho (SharedPreferences) e vale ao reabrir; trocar recria a tela na hora, mantendo a aba aberta.

## Versão 1.2 (2026-12-16)

Organizado por abas, a pedido do Gerson: **Temperatura** (temperatura da bateria/processador e guia de faixas), **Bateria** (nível, saúde, voltagem, corrente e guia de leitura) e **Wi-Fi** (sinal ao vivo e histórico do último minuto). Cabeçalho e abas ficam fixos no topo; só o conteúdo da aba escolhida aparece. Inclui a correção de permissão do Wi-Fi da v1.1.

## Versão 1.1 (2026-12-16)

Correção do Wi-Fi: na v1.0, instalada e testada no POCO, a bateria leu certo (63%, saúde boa, 3,94 V, 304 mA), mas o Wi-Fi aparecia como "sem rede conectada" mesmo conectado. Causa: o Android atual esconde os dados da conexão (sinal, rede, IP) de aplicativos sem a permissão de dispositivos Wi-Fi próximos. A v1.1 pede essa permissão (`NEARBY_WIFI_DEVICES` com `neverForLocation`, sem localização; localização fina só em Android 12 ou anterior), detecta a conexão pelo transporte Wi-Fi e mostra um botão "Liberar leitura do Wi-Fi" quando a permissão falta.

## Versão 1.0 (2026-12-16)

Visual FyreBlack (preto, laranja/vermelho de fogo, "Pax • Ora et Labora"), atualizando a cada segundo:

- Temperatura da bateria, com estado (normal/aquecendo/quente), mínima e máxima da sessão e tentativa de leitura da temperatura do processador (depende de o aparelho liberar).
- Bateria: nível, carregando ou não, saúde, voltagem e corrente quando o aparelho informa.
- Wi-Fi ao vivo: sinal em dBm com qualidade, banda/canal/frequência, velocidade do link (envio/recepção), nome da rede quando o Android libera e IP do celular.
- Histórico do sinal do último minuto, com média, melhor e pior amostra.

Permissões: apenas estado do Wi-Fi e da rede. Sem internet, sem coleta: tudo é lido no aparelho.

## Como compilar

`./build.sh` — usa o JDK 17 e as ferramentas do Android em `tools/` (baixadas na primeira compilação) e gera o APK assinado em `~/workspace/your_files/FyreBlack-Monitor.apk`. A chave de assinatura fica em `fyreblack-debug.keystore`, nesta pasta: manter a mesma chave para as próximas versões instalarem por cima.

Código em Java (uma única tela, `MainActivity.java`), sem bibliotecas externas. Pacote `com.fyreblack.monitor`, Android 8.0+ (API 26), alvo API 34.

## Pendências de confirmação (aguardando teste do Gerson no POCO)

- v1.14: botão "Fechar todos" abriu a janela de seleção com caixinhas? Tamanhos de cache apareceram na lista?
- Cartão "Outras temperaturas" (v1.9): alguma zona térmica legível apareceu?
- Aba Wi-Fi lendo o sinal após a permissão de dispositivos Wi-Fi próximos (v1.1+).
- Tema branco e idiomas inglês/espanhol (v1.3).

## Próximos passos possíveis (só implementar se o Gerson escolher/pedir)

- Testes de rede e velocidade: ping para roteador/internet, perda de pacotes, jitter, download/upload.
- Scanner de redes Wi-Fi vizinhas, canais, congestionamento e sugestão de canal.
- Histórico salvo de temperatura/sinal e alertas.
- Sinal da rede móvel, RAM, armazenamento e dados do aparelho.
- Widget na tela inicial.
- Ferramentas de técnico (calculadora de sub-rede, conversor dBm/mW/µW, teste de porta).
