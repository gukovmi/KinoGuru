---
name: migrate-screen-to-compose
description: Подробная инструкция и паттерны архитектуры для миграции XML-экранов (ViewBinding, XML Layouts, RecyclerView, ViewPager) на Jetpack Compose в проекте KinoGuru, основанные на референсных коммитах ccef928c84663d24f388b352edaab8392890614f и 4b570c14cd242e0fe5d95e458fe697314e1239f7.
---

# Гайд по миграции XML-экранов на Jetpack Compose (KinoGuru Style)

Данный навык описывает процесс перевода экранов с традиционной XML-разметки (ViewBinding, XML layouts, RecyclerView, ViewPager2) на Jetpack Compose в проекте **KinoGuru**, в точном соответствии со стилем написания кода из коммитов `ccef928c84663d24f388b352edaab8392890614f` и `4b570c14cd242e0fe5d95e458fe697314e1239f7`.

---

## 1. Конфигурация модуля (`build.gradle`)

1. **Замена плагина разметки**:
   - Удалить `apply from: "$rootDir/viewBinding.gradle"`.
   - Добавить `apply from: "$rootDir/compose.gradle"`.

2. **Зависимости (подключать строго по необходимости для конкретного экрана)**:
   - **UI / Дизайн модули**:
     - `:core-presentation` — если требуется расширение `observeAsNotNullableState()`.
     - `:design-resource` — для доступа к ресурсам/теме `AppTheme` (например, в `@Preview`).
     - `:design-uikit` — если на экране используются общие компоненты дизайн-системы (например, `AppBar`).
   - **Compose-библиотеки**:
     - `libraries.composeMaterial`, `libraries.composeFoundation`, `libraries.composeUiTooling` — базовый набор для верстки на Compose.
     - `libraries.glideCompose` — подключать только если на экране есть асинхронная загрузка изображений через Glide.
     - `libraries.shimmerCompose` — подключать только если на экране требуется скелетон/шиммер анимация.

---

## 2. Слой Фрагмента (`Fragment`)

Фрагмент становится тонким адаптером для вызова Compose UI:

1. **Конструктор**:
   - Заменить XML layout на `NO_CONTENT_LAYOUT_ID`:
     ```kotlin
     class SomeFeatureFragment : Fragment(NO_CONTENT_LAYOUT_ID)
     ```
     или от `BaseFragment(NO_CONTENT_LAYOUT_ID)`.

2. **Удаление ViewBinding**:
   - Удалить `binding by viewBinding(...)` и всю работу с XML-вьюшками (`findViewById`, настройку адаптеров RecyclerView и т.д.).

3. **`onCreateView` через `createComposeView`**:
   - Использовать `createComposeView`:
     ```kotlin
     override fun onCreateView(
         inflater: LayoutInflater,
         container: ViewGroup?,
         savedInstanceState: Bundle?
     ): View = createComposeView {
         val state by viewModel.state.observeAsNotNullableState()

         SomeFeatureScreen(
             state = state,
             onAction = viewModel::someAction,
         )
     }
     ```
   - Коллбеки действий пользователя прокидывать во внешний Composable через ссылки на методы ViewModel (`viewModel::someAction`).

---

## 3. Компоновка экрана (`[Feature]Screen.kt`)

Файл экрана создаётся в пакете `ui` с именем `[Feature]Screen.kt`.

### 3.1 Архитектура Composable-функций
- **Основная функция**: `internal fun [Feature]Screen(...)` — принимает текущий `state` и лямбды для пользовательских событий.
- **Ветвление UI по структуре существующего State**:
  - Если в существующем стейте экрана выделены отдельные состояния (например, `Loading`, `Content`, `Error`), то логично разделить UI на приватные Composable-функции для каждого состояния:
    ```kotlin
    when (state) {
        FeatureState.Loading -> LoadingState(...)
        is FeatureState.Content -> ContentState(...)
    }
    ```
  - Если стейт экрана плоский (data class), ветвление не требуется — UI описывается в единой иерархии с приватными секциями при необходимости.

### 3.2 Использование дизайн-системы и токенов темы
- **Тулбар/Верхняя панель**: Если на экране есть AppBar со стрелкой назад или заголовком, использовать `AppBar` и `NavigationIconParams` из `:design-uikit`:
  ```kotlin
  AppBar(
      text = stringResource(R.string.some_title),
      navigationIconParams = NavigationIconParams(
          NavigationIcon.BACK,
          onNavigationIconClick,
      )
  )
  ```
- **Цвета и типографика**: Использовать семантические токены Material 3:
  - `MaterialTheme.colorScheme.surfaceContainerHighest`, `MaterialTheme.colorScheme.onBackground` и т.д.
  - `MaterialTheme.typography.titleLarge`, `MaterialTheme.typography.bodyMedium` и т.д.

### 3.3 Шиммеры и Скелетоны
- Вместо XML `ShimmerFrameLayout` использовать модификатор `.shimmer()` из `com.valentinilk.shimmer` на родительском контейнере, внутри которого размещаются плейсхолдеры (`Box` с цветом `MaterialTheme.colorScheme.surfaceContainerHighest`).

### 3.4 Загрузка изображений (Glide Compose)
- Если требуется сложная кастомизация (блюр, рамка, обработка состояний загрузки/ошибки), использовать `GlideSubcomposition`:
  ```kotlin
  GlideSubcomposition(
      modifier = Modifier.fillMaxSize(),
      model = imageUrl,
      requestBuilderTransform = { it.thumbnail() }
  ) {
      when (state) {
          RequestState.Failure -> Unit
          RequestState.Loading -> { /* Shimmer placeholder */ }
          is RequestState.Success -> Image(painter = painter, contentDescription = null)
      }
  }
  ```

### 3.5 Строки с HTML-разметкой
- Если строковые ресурсы содержат теги `<b>`, `<br/>` и т.д., использовать:
  ```kotlin
  Text(text = AnnotatedString.fromHtml(stringResource(R.string.some_html_text, arg)))
  ```

### 3.6 Использование `AndroidView` (только для View без аналогов на Compose)
- `AndroidView` применяется **исключительно** для тех View, у которых нет готовых Compose-аналогов:
  - `FragmentContainerView` (для навигации через Cicerone/FragmentManager).
  - Сторонние View-библиотеки без Compose-версии (например, `YouTubePlayerView`).
  - Для стандартных компонентов (кнопки, списки, табы, текст, скролл) всегда используются нативные Compose-компоненты.

### 3.7 Списки и Pager
- `RecyclerView` заменяются на `LazyColumn`, `LazyRow` или `FlowRow`.
- `ViewPager2` заменяется на Compose `HorizontalPager` с `rememberPagerState`.

### 3.8 Preview (`@PreviewLightDark`)
- Обязательно добавлять превью экрана с поддержкой светлой и тёмной темы:
  ```kotlin
  @PreviewLightDark
  @Composable
  private fun SomeFeatureScreenPreview() {
      AppTheme {
          Surface {
              SomeFeatureScreen(
                  state = ...,
                  onAction = {},
              )
          }
      }
  }
  ```

---

## 4. Очистка ресурсов и неиспользуемого кода

После успешного переноса UI на Compose обязательно удалить старые артефакты:
1. XML-макеты экрана из `src/main/res/layout/` (фрагменты, контент, скелетоны, айтемы списков).
2. XML-меню из `src/main/res/menu/` (если переносился `BottomNavigationView` / меню).
3. Адаптеры, ViewHolder, DiffUtil файлы (а также соответствующие `@Inject` зависимости во фрагменте).
4. Неиспользуемые `dimens.xml`, если размеры перенесены в dp внутри Compose.
5. Если в `AndroidView` используется `FragmentContainerView`, вынести его id в `res/values/ids.xml` (например, `<item name="container" type="id"/>`).
