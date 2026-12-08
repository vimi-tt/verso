# Verso Recap — Documento de Design

Escopo: somente a experiência do recap de fim de ano do Verso.
Complementa o UI_DESIGN_GUIDELINES.md. Em caso de conflito, este documento vence dentro do recap.

> Diagnóstico: a versão atual ficou simples porque trata o recap como uma lista de estatísticas.
> O recap é uma sequência cinematográfica. Cada tela tem um único protagonista, movimento
> próprio, cor própria e um momento de surpresa. Nada de cartões com texto em cima de fundo liso.

---

## 1. Princípios

1. **Um protagonista por tela.** Um número, uma capa ou um nome ocupa mais da metade da tela.
2. **Tipografia como imagem.** Textos enormes, cortados pela borda, sobrepostos às capas.
3. **Tudo se move, com propósito.** Entrada, permanência e saída têm coreografia. Nada aparece pronto.
4. **A cor vem da música.** Cada tela herda a paleta da capa em destaque.
5. **Ritmo.** Alterne telas densas (listas) com telas de impacto (um número gigante).
6. **Revelação.** O ranking nunca aparece de uma vez; sobe do 5º ao 1º.
7. **Honestidade.** Sem dado, a tela é pulada. Nunca inventar.

---

## 2. Sistema visual

### 2.1 Cor
- Fundo base: `#0B0B0F`.
- Cada tela define 3 cores a partir da capa-protagonista:
  - `dominant`: fundo em gradiente.
  - `vibrant`: destaques e números.
  - `onColor`: texto, escolhido por contraste (mínimo 4.5:1; se falhar, escurecer ou clarear o fundo em 10% até passar).
- Extração com Palette/Coil, ordenada por saturação. Se a capa for quase cinza, usar o acento do Verso como `vibrant`.
- Gradiente de fundo: `dominant` escurecido a 55% no topo para `dominant` a 90% na base, com ruído sutil (grão de 4% de opacidade) para não parecer plástico.
- Transição de cor entre telas: interpolar as três cores em 600 ms, sem corte seco.

### 2.2 Tipografia
- Números gigantes: peso 900, tamanho 160 a 220 sp, espaçamento de letras -4%.
- Títulos de tela: peso 800, 40 a 56 sp, caixa alta opcional na abertura.
- Frases de apoio: peso 500, 18 a 22 sp, opacidade 85%.
- Rótulos pequenos: peso 700, 12 sp, caixa alta, espaçamento +10%.
- Usar a fonte do Verso. Para os números, usar tabular figures para que a contagem não "pule".
- Recorte: o texto gigante pode sair 8 a 12% da tela. Faz parte do estilo.

### 2.3 Formas e fundo animado
- Formas orgânicas (círculos, pílulas, blobs) grandes, desfocadas, em `vibrant` com 25 a 40% de opacidade.
- Cada tela tem 3 a 5 formas com movimento lento e contínuo (deriva de 20 a 40 s), parallax em relação ao conteúdo.
- Formas reagem ao avanço: ao mudar de tela, deslocam-se 120 dp na direção do gesto.
- Usar `RenderEffect` blur no Android 12+; abaixo disso, gradientes radiais pré-borrados (sem blur em tempo real).

### 2.4 Capas
- Cantos 20 dp nas listas, 28 dp no protagonista.
- Sombra colorida (cor `vibrant`, 35%, raio 40 dp, deslocamento y 16 dp).
- No artista nº 1 e na música nº 1: a capa também aparece ampliada, desfocada e escurecida como pano de fundo.

### 2.5 Espaçamento
- Margens laterais 24 dp. Respeitar insets de sistema (status bar e gestos).
- Zona segura superior de 72 dp por causa das barras de progresso.
- Base 8 dp para todos os espaçamentos.

---

## 3. Chrome da experiência

### 3.1 Barras de progresso
- Segmentos no topo, altura 3 dp, espaçamento 4 dp, cantos arredondados.
- Segmento ativo preenche linearmente durante a duração da tela; os concluídos ficam cheios; os próximos, a 30%.
- Cor: `onColor` da tela atual.

### 3.2 Gestos
- Toque no terço direito: avança. Terço esquerdo: volta. Centro: nada.
- Segurar: pausa tudo (progresso, animações de entrada concluídas congelam, áudio pausa) e esconde a interface por 0 ms; ao soltar, retoma.
- Deslizar para baixo: fecha com a tela encolhendo em direção ao canto e esmaecendo.
- Feedback tátil leve ao avançar e pesado na revelação do nº 1.

### 3.3 Controles
- Botão de fechar (canto superior direito) e botão de som (ao lado), 40 dp, fundo translúcido em pílula, igual à barra do topo da tela inicial.
- Botão de compartilhar só na tela final e na tela atual via ícone discreto na base.

### 3.4 Duração por tela
- Telas de impacto: 5 s.
- Listas: 7 a 8 s (a revelação ocupa 4 s).
- Quiz: espera o toque, sem tempo, e depois 5 s na revelação.
- Resumo final: sem avanço automático.

---

## 4. Coreografia padrão

Todas as animações usam spring, nunca linear, exceto a barra de progresso.

| Elemento | Entrada | Spring |
|---|---|---|
| Número gigante | conta de 0 até o valor em 1200 ms (ease-out forte), com escala 0.85 para 1 | stiffness médio-baixo |
| Título | sobe 32 dp e aparece, atraso 150 ms | amortecimento médio |
| Capa | escala 0.8 para 1, giro de 4 graus para 0, atraso 250 ms | amortecimento baixo (leve ricochete) |
| Itens de lista | sobem em cascata, intervalo de 90 ms | amortecimento médio |
| Frase de apoio | fade, atraso 600 ms | linear 300 ms |

Saída: tudo sai em 250 ms, subindo 16 dp e esmaecendo, enquanto a próxima tela já entra.
Reduzir animações: se a configuração do sistema estiver ativa, usar apenas fade de 150 ms, sem contagem nem formas em movimento.

---

## 5. Telas

### 0. Abertura
- Fundo: gradiente no acento do Verso, formas grandes se expandindo a partir do centro.
- Texto central: "Seu ano em música" e, abaixo, o ano em 200 sp.
- Letras do ano entram uma a uma com leve rotação.
- Frase de apoio: "Um recap só seu, feito no seu aparelho."

### 1. Tempo total
- Protagonista: minutos totais, 200 sp, contando.
- Apoio: equivalência em dias inteiros e uma comparação divertida (ex.: "isso dá X filmes seguidos").
- Fundo: faixas horizontais ondulando como um equalizador gigante.
- Segundo ato (2 s depois): "Seu dia mais intenso foi [data], com [N] minutos." Mostrar a data em destaque.

### 2. Quiz da música nº 1
- Tela interativa: "Qual foi a música que você mais ouviu?"
- 4 opções em cartões grandes com capa (a correta + 3 do top 10).
- Ao tocar: o cartão escolhido pulsa; os errados esmaecem; a correta sobe e vira a revelação.
- Se acertar: confete discreto de formas na cor da capa. Se errar: "Quase. Foi esta."
- Sem pressão de tempo.

### 3. Revelação da música nº 1
- Capa gigante centralizada, discos/anéis concêndricos expandindo atrás (efeito de onda sonora).
- Título da música em 48 sp, artista abaixo.
- Contador: "[N] reproduções".
- Trecho da música toca aqui, com fade-in de 800 ms.

### 4. Top 5 músicas
- Lista que se revela do 5º para o 1º.
- Cada linha: posição em 56 sp (peso 900, na cor `vibrant`), capa 64 dp, título, artista.
- A linha do 1º tem o dobro da altura, fundo com blur da capa e leve brilho.
- Números de posição entram deslizando da esquerda; capas pulam.

### 5. Artista nº 1
- Fundo: capa/foto do artista ampliada, desfocada, escurecida.
- Nome do artista em tamanho gigante, cortado pela borda, em duas linhas se necessário.
- Três métricas em linha: minutos, músicas diferentes ouvidas, primeira vez ouvido.
- Mês de pico destacado: "Seu auge foi em [mês]."

### 6. Top 5 artistas
- Layout em pódio: o 1º central e maior, 2º e 3º laterais menores, 4º e 5º em linha abaixo.
- Imagens circulares com anel na cor `vibrant`.
- Revelação em cascata do 5º ao 1º.

### 7. Top 5 álbuns
- Capas empilhadas em leque (rotações de -12 a +12 graus), a nº 1 na frente.
- Ao tocar ou após 3 s, o leque se abre em lista.
- Mostrar quantas faixas diferentes de cada álbum foram ouvidas ("12 de 14 faixas").

### 8. Gêneros (condicional)
- Mostrar somente se pelo menos 70% das reproduções tiverem gênero.
- Visual: bolhas proporcionais flutuando, a maior no centro com o nome do gênero.
- Frase: "Você viveu de [gênero]."

### 9. Evolução do ano
- Gráfico de barras mensais, 10 meses (jan a out/nov), barras crescem de baixo para cima em cascata.
- O mês de pico destaca-se (cor `vibrant`, outras a 35%) e ganha um rótulo flutuante.
- Capa da música mais ouvida de cada mês como miniatura sobre cada barra, se couber.

### 10. Idade musical
- Protagonista: um número ("29") em 220 sp com a explicação embaixo.
- Gráfico de pontos por década de lançamento, com a faixa predominante destacada.
- Cálculo transparente: mediana ponderada dos anos de lançamento. Mostrar a fórmula em texto pequeno ("baseada nos anos de lançamento das suas músicas").

### 11. Perfil de ouvinte
- Cartão grande com nome do perfil, ilustração gerada por formas e 3 traços definidores.
- Regras determinísticas, por exemplo:
  - Explorador: muitas músicas e artistas novos.
  - Fiel: poucas músicas com muitas repetições.
  - Noturno: maioria das reproduções entre 22h e 4h.
  - Maratonista: sessões longas sem pausa.
- Mostrar o critério ("Você ouviu 412 artistas novos neste ano").

### 12. Resumo final
- Cartão vertical 9:16 pensado para compartilhar: top 3 músicas, top 3 artistas, minutos totais, perfil.
- Fundo em colagem de capas desfocadas.
- Botões: Compartilhar, Salvar imagem, Criar playlist "Top do ano", Rever.
- Sem avanço automático.

---

## 6. Compartilhamento

- Cada tela é renderizável como imagem 1080x1920 por canvas fora da tela, com as mesmas cores e fontes.
- Animações viram o quadro final (estado concluído).
- Marca discreta "Verso Recap [ano]" na base. Nenhum logo ou arte de terceiros.
- Gerar imagens em segundo plano e com cache, para o compartilhamento ser instantâneo.

---

## 7. Áudio

- Trecho de música da faixa em destaque nas telas 3, 4 e 5, com fade-in e fade-out de 600 ms.
- Respeitar foco de áudio: se outro app estiver tocando, pedir foco e restaurar a fila anterior ao sair.
- Botão de som persistente; começa ativado se o usuário estava ouvindo música no Verso.

---

## 8. Estados e bordas

- **Pouco histórico** (menos de 5 h): versão reduzida com 4 telas e mensagem de quanto falta para a versão completa.
- **Sem capa:** usar placeholder com a inicial da faixa sobre gradiente do acento.
- **Empates:** desempatar por minutos ouvidos, depois pela reprodução mais recente.
- **Artistas colaborativos:** contar pelo artista principal da faixa; documentar a regra.
- **Faixas removidas do catálogo:** manter com os dados guardados no histórico.
- **Telas pequenas (menos de 360 dp de largura):** reduzir números gigantes em 20%.
- **Tablets e dobráveis:** manter proporção de celular centralizada, com fundo desfocado nas laterais.

---

## 9. Implementação (Jetpack Compose)

- Um `RecapScreen` com `HorizontalPager` desativado para gestos nativos, controlado por uma máquina de estados própria (índice, pausado, progresso).
- Cada tela é um composable independente que recebe `RecapState` e `isActive`; a animação de entrada dispara quando `isActive` vira verdadeiro.
- Animações com `Animatable` e `spring`; contagem com `animateIntAsState` ou `Animatable<Float>` formatada.
- Fundo: `Canvas` com `drawIntoCanvas`, formas em `Path`; blur por `Modifier.blur` (API 31+) e fallback pré-renderizado.
- Cores: calcular na camada de dados e guardar em cache por capa.
- Pré-carregar capas e cores das próximas 2 telas.
- Desempenho: manter 60 fps; sem alocação dentro de `draw`; limitar formas a 5 por tela; usar `graphicsLayer` para transformações.
- Acessibilidade: descrições de conteúdo, ordem de leitura correta, alvo de toque mínimo de 48 dp, opção de avanço manual nas configurações.

---

## 10. Critérios de aceite

- [ ] Nenhuma tela é só texto sobre fundo liso.
- [ ] Cada tela tem protagonista, paleta própria e animação de entrada distinta.
- [ ] Rankings são revelados do último para o primeiro.
- [ ] Quiz funciona e a revelação tem ênfase tátil e visual.
- [ ] Transições entre telas interpolam cores e formas.
- [ ] Exportação 1080x1920 funciona em todas as telas.
- [ ] Respeita reduzir animações e foco de áudio.
- [ ] Mantém 60 fps em aparelho intermediário.
- [ ] Modo debug com dados falsos mostra todas as telas.
