# Fluent v0.1

Aplicativo PWA de inglês e espanhol com 72 cartões, áudio automático, repetição, reconhecimento de fala, dicionário e progresso local.

## Publicação
Em Settings > Pages, escolha Deploy from a branch, main / (root), e Save. Abra a URL HTTPS no Chrome Android e selecione Instalar aplicativo ou Adicionar à tela inicial.

## Limitações
- Síntese e reconhecimento pela Web Speech API dependem do navegador e das vozes instaladas; reconhecimento pode exigir internet e não mede sotaque.
- Free Dictionary API para inglês; espanhol tem busca local e link ao Wikcionário.
- Revisão simples de 1/3/7/14/30 dias; progresso localStorage e exportação JSON.
- Cache offline após primeiro acesso HTTPS; áudio offline e reprodução com tela desligada dependem do dispositivo.
- Tatoeba, FreeDict, Kaikki e TS-FSRS são referências para expansão, ainda não incorporadas. Não há API de IA paga nem corpus externo redistribuído.

## Referências
- https://tatoeba.org/en/downloads
- https://freedict.org/downloads/
- https://kaikki.org/
- https://github.com/open-spaced-repetition/ts-fsrs
- https://dictionaryapi.dev/
