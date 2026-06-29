# SP Transit Escape - Aplicativo de Rotas Alternativas em São Paulo

Um aplicativo Android que ajuda motoristas a encontrar rotas alternativas evitando o trânsito intenso no estado de São Paulo.

## 🚀 Funcionalidades

- **Mapa Interativo**: Visualização do mapa de São Paulo com Google Maps
- **Localização em Tempo Real**: Usa GPS para mostrar sua posição atual
- **Rotas Alternativas**: Sugere caminhos alternativos evitando trânsito, pedágios e rodovias congestionadas
- **Toque no Mapa**: Defina destinos tocando diretamente no mapa
- **Integração com APIs**: Pronto para integrar com Google Directions API e APIs de trânsito em tempo real

## 📋 Requisitos

- Android Studio Arctic Fox ou superior
- Android SDK 24+ (Android 7.0)
- API Key do Google Maps (necessário para funcionamento)

## 🔧 Configuração

### 1. Obter API Key do Google Maps

1. Acesse [Google Cloud Console](https://console.cloud.google.com/)
2. Crie um novo projeto ou selecione um existente
3. Ative as seguintes APIs:
   - Maps SDK for Android
   - Directions API
   - Geolocation API
4. Crie uma credencial (API Key)
5. Restrinja a chave para uso apenas no seu aplicativo

### 2. Configurar a API Key

Substitua `SUA_API_KEY_AQUI` nos seguintes arquivos:

**app/src/main/AndroidManifest.xml** (linha 21):
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="SUA_API_KEY_AQUI" />
```

**app/src/main/java/com/sp/transitescape/TrafficRouteService.kt** (linha 24):
```kotlin
private const val GOOGLE_DIRECTIONS_API_KEY = "SUA_API_KEY_AQUI"
```

### 3. Abrir no Android Studio

1. Abra o Android Studio
2. Selecione "Open an Existing Project"
3. Navegue até a pasta `SPTransitEscape`
4. Aguarde o Gradle sincronizar
5. Execute no emulador ou dispositivo físico

## 🏗️ Estrutura do Projeto

```
SPTransitEscape/
├── app/
│   ├── src/main/
│   │   ├── java/com/sp/transitescape/
│   │   │   ├── MainActivity.kt              # Tela principal com mapa
│   │   │   └── TrafficRouteService.kt       # Serviço de rotas e trânsito
│   │   ├── res/
│   │   │   ├── layout/activity_main.xml     # Layout da interface
│   │   │   ├── values/
│   │   │   │   ├── colors.xml               # Cores do tema
│   │   │   │   ├── strings.xml              # Strings
│   │   │   │   └── themes.xml               # Tema do app
│   │   │   └── mipmap-hdpi/                 # Ícones do app
│   │   └── AndroidManifest.xml              # Configurações do app
│   └── build.gradle.kts                     # Dependências do módulo app
├── build.gradle.kts                         # Configuração do projeto
├── settings.gradle.kts                      # Configurações do Gradle
└── gradle.properties                        # Propriedades do Gradle
```

## 🎨 Interface

O aplicativo possui:
- Mapa ocupando a maior parte da tela
- Painel inferior com:
  - Campo para digitar destino
  - Botão "Minha Localização" para centralizar no GPS
  - Botão "Evitar Trânsito" para calcular rota alternativa
  - Indicador de carregamento

## 🛣️ Como Usar

1. **Permitir Localização**: Na primeira execução, conceda permissão de localização
2. **Ver Mapa**: O mapa mostra a região de São Paulo
3. **Definir Destino**:
   - Digite um endereço no campo de texto, OU
   - Toque longo no mapa para marcar um ponto
4. **Buscar Rota**: Clique em "🚀 Evitar Trânsito"
5. **Visualizar Rota**: A rota alternativa será desenhada no mapa em laranja

## 🔌 APIs Integradas

- **Google Maps SDK**: Exibição do mapa e marcadores
- **Google Directions API**: Cálculo de rotas alternativas
- **Fused Location Provider**: Localização precisa do dispositivo
- **Retrofit**: Cliente HTTP para chamadas de API

## 🚦 Futuras Melhorias

Para produção, considere implementar:

- [ ] Integração com API de trânsito em tempo real (Waze, TomTom, HERE)
- [ ] Histórico de rotas salvas
- [ ] Notificações de trânsito na rota
- [ ] Modo offline com mapas baixados
- [ ] Compartilhamento de rota
- [ ] Estimativa de tempo de chegada (ETA)
- [ ] Opções de transporte (carro, moto, bicicleta)
- [ ] Favoritos de destinos frequentes

## 📝 Licença

Este projeto é um exemplo educacional. Para uso comercial, obtenha as licenças apropriadas das APIs utilizadas.

## ⚠️ Importante

- Este é um projeto de demonstração
- Para uso em produção, implemente tratamento robusto de erros
- Adicione autenticação e segurança adequada
- Teste extensivamente antes de publicar
- Cumpra os termos de uso do Google Maps Platform

## 🤝 Contribuição

Sinta-se à vontade para melhorar este projeto com:
- Melhores algoritmos de rota
- Integração com mais APIs de trânsito
- Melhorias de UI/UX
- Suporte a mais cidades

---

**Desenvolvido para ajudar motoristas paulistanos a fugirem do trânsito!** 🚗💨
