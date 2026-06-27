# SciCalc — Android Scientific Calculator

A scientific calculator app built natively for Android with **Kotlin** and **Jetpack Compose**, going beyond the standard four-operation calculator to support trigonometry, hyperbolic functions, matrix algebra, permutations/combinations, and descriptive statistics.

## Features

### Core (Basic Mode)
- Addition, subtraction, multiplication, division
- Percentage, parentheses, decimal input
- Clear and backspace
- Calculation history (tap a past result to reuse it)

### Scientific Mode
- Trigonometric functions: `sin`, `cos`, `tan`
- Inverse trigonometric functions: `sin⁻¹`, `cos⁻¹`, `tan⁻¹`
- Hyperbolic functions: `sinh`, `cosh`, `tanh`
- Logarithms: `log` (base 10), `ln` (natural log)
- Square root, exponentiation (`^`)
- Factorial (`n!`)
- Permutations (`nPr`) and Combinations (`nCr`)
- Constants: `π`, `e`
- Degree / Radian angle mode toggle

### Matrix Mode
- Matrix sizes from 2×2 up to 4×4
- Addition, subtraction, multiplication of two matrices (A, B)
- Transpose (`Aᵗ`, `Bᵗ`)
- Determinant (`det(A)`, `det(B)`) — computed recursively via cofactor expansion, works for any size up to 4×4
- Inverse (`A⁻¹`, `B⁻¹`) — via the adjugate/cofactor method, with a clear error if the matrix is singular

### Statistics Mode
- Enter a list of numbers (comma or space separated)
- Computes: count, sum, mean, median, mode, range
- Sample and population variance
- Sample and population standard deviation

## Architecture

The app is split into three clean layers:

```
com.example.scicalc
├── engine/                  # Pure Kotlin math logic — no Android dependencies
│   ├── ExpressionEngine.kt  # Tokenizer → Shunting-Yard parser → RPN evaluator
│   ├── Matrix.kt            # Matrix add/sub/multiply/transpose/det/inverse
│   └── StatisticsEngine.kt  # Mean/median/mode/variance/std-dev
├── CalculatorViewModel.kt   # Single ViewModel holding all UI state
├── MainActivity.kt          # Compose entry point
└── ui/
    ├── AppShell.kt          # Mode-switcher tab bar
    ├── components/          # Reusable display, keys, inputs
    └── screens/             # BasicScreen, ScientificScreen, MatrixScreen, StatsScreen
```

**Why this structure?** The `engine` package contains zero Android imports, so the actual math (expression parsing, matrix operations, statistics) is fully unit-testable in plain Kotlin/JVM, independent of the UI. This was verified during development with a standalone test runner covering operator precedence, parentheses, unary minus, factorial, nPr/nCr, degree/radian trig conversion, matrix inverse correctness (A × A⁻¹ = I), and statistics against hand-calculated expected values — all passing.

The expression engine uses a proper **Shunting-Yard algorithm** (infix → postfix/RPN → evaluation) rather than naive string `eval`, so it correctly respects operator precedence and parentheses, e.g. `2+3*4` evaluates to `14`, not `20`.

## Getting Started

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (Hedgehog or newer recommended)
- JDK 17 (bundled with recent Android Studio)

### Build & Run
1. Clone the repo:
   ```bash
   git clone https://github.com/<your-username>/SciCalc.git
   ```
2. Open the folder in Android Studio (`File → Open`, select the `SciCalc` folder).
3. Let Gradle sync (Android Studio will download the Android Gradle Plugin and dependencies automatically).
4. Click **Run** (▶) on an emulator or physical device running Android 7.0 (API 24) or higher.

### Tech Stack
- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose (Material 3)
- **Architecture:** ViewModel + Compose state (`mutableStateOf`)
- **Min SDK:** 24 (Android 7.0) · **Target SDK:** 34

## Screenshots

*(Add screenshots here after running the app — e.g. `docs/basic.png`, `docs/scientific.png`, `docs/matrix.png`, `docs/stats.png`)*

## Possible Future Extensions
- Persist calculation history across app restarts (Room/DataStore)
- Graphing mode for functions
- Unit conversion mode
- Larger matrix sizes via a generic NxN solver (Gaussian elimination)

## License
MIT — see [LICENSE](LICENSE).
