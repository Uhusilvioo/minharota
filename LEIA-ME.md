# Minha Rota - passo a passo (melhor fazer num computador)

## 1. Banco de dados (Firebase, plano gratuito)
1. Em console.firebase.google.com, crie um projeto.
2. Crie um "Realtime Database".
3. Na aba Regras, cole o conteúdo de firebase-regras.json e publique.
4. Copie a URL do banco (https://...firebaseio.com ou ...firebasedatabase.app).

## 2. GitHub
1. Crie um repositório público em github.com.
2. Envie o CONTEÚDO desta pasta (não o zip), incluindo a pasta oculta .github.
   Se ela não subir, use "Add file > Create new file", com o nome .github/workflows/apk.yml, e cole o conteúdo.
3. Em Settings > Pages, escolha "Deploy from a branch", branch main, pasta /docs.
   Essa é a URL da página do mapa: https://SEU-USUARIO.github.io/NOME-DO-REPOSITORIO/

## 3. APK
1. Na aba Actions, abra "Gerar APK" e espere o sinal verde.
2. Baixe MinhaRota-apk, extraia e instale o app-debug.apk no celular (permita instalar apps desconhecidos).

## 4. Uso
Preencha as duas URLs, toque em Iniciar, permita a localização precisa,
toque em Iniciar de novo e depois em Compartilhar link.

## Limites
- O aviso de rastreio fica visível e quem está com o celular pode parar.
- Se o app for encerrado ou o celular reiniciar, é preciso iniciar de novo.
- Em Xiaomi, Samsung etc., deixe a bateria do app como "Sem restrições".
- Pontos ainda não enviados se perdem se o app for fechado.
- Quem tem o link vê o percurso (e, com conhecimento técnico, pode inserir pontos falsos).
- Os percursos ficam salvos até você apagar no console do Firebase.
