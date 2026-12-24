# Caçador de Dinossauros Acessível

Jogo Android acessível para pessoas cegas, criado por **Marciano dos Santos**,
professor e especialista em acessibilidade, de Maceió, Alagoas.

Dinossauros se aproximam com rugidos reais em som estéreo: você ouve de que
lado eles vêm, mira e atira para a esquerda, o centro ou a direita. Tudo é
jogado pelo som, com botões grandes e leitura completa pelo leitor de tela,
em português.

## Como é o jogo

- 10 fases: floresta, rio, pântano, caverna, vulcão, ninho, planície,
  desfiladeiro, vale dos gigantes e o vale final
- Espécies com comportamento próprio: velociraptor rápido e fraco,
  pterodáctilo veloz, tricerátopo e estegossauro fortes, anquilossauro
  blindado e o tiranossauro chefe gigante no fim da fase 10
- Mirar fala a espécie, a direção, a distância e a vida do dinossauro
- Atirar nas três direções, recarregar, trocar de arma (pistola, espingarda,
  fuzil e metralhadora), granada, kit médico e pegar itens
- Fugir e se esconder atrás da pedra, situação e inventário falados,
  progresso salvo
- Rugidos e sons reais de biblioteca, com volume conforme a distância

## Acessibilidade

- Feito para jogar só pelo som, com leitor de tela
- Botões grandes, tudo em português do Brasil
- Direção do inimigo pelo som estéreo e pela fala
- Visual pensado também para baixa visão

## Código-fonte

Aplicativo Android nativo em Java, pacote `br.com.marciano.dinossauro`,
minSdk 21, targetSdk 34. O código está em `src/`, os sons em `res/raw/` e o
script `compilar.sh` mostra como o APK é montado com JDK e Android SDK.

## Criador

Marciano dos Santos — professor, especialista em acessibilidade e criador de
jogos e aplicativos acessíveis para pessoas com deficiência visual.
