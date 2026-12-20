# Virtual Patient Simulator

A Java-based desktop application that simulates drug behaviour within the human body using **pharmacokinetic (PK)** and **pharmacodynamic (PD)** models.

The application allows users to configure patients, drugs, dosing regimens and simulation parameters, then analyse drug concentration and therapeutic effects over time. It also supports virtual patient population simulations to explore how individual variability affects drug response.

This project was developed as a university Object-Oriented Programming (OOP) project by a team of three members.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Key Features](#key-features)
- [Technologies Used](#technologies-used)
- [System Architecture](#system-architecture)
- [Team Responsibilities](#team-responsibilities)
- [Pharmacokinetic Models](#pharmacokinetic-models)
- [Numerical Methods](#numerical-methods)
- [Virtual Patient Population](#virtual-patient-population)
- [Installation and Execution](#installation-and-execution)
- [Testing](#testing)
- [Screenshots](#screenshots)
- [Limitations](#limitations)

---

## Project Overview

The Virtual Patient Simulator provides an interactive environment for exploring how drugs are absorbed, distributed, metabolised and eliminated within a simulated human body.

Users can:

- Configure patient characteristics and drug parameters.
- Select pharmacokinetic compartment models.
- Create different dosing schedules.
- Simulate drug concentration over time.
- Evaluate pharmacodynamic responses.
- Analyse important pharmacokinetic metrics.
- Generate and simulate virtual patient populations.
- Export simulation results for further analysis.

The project combines mathematical modelling, numerical computation, object-oriented programming and graphical user interface development into one integrated application.

**Disclaimer:** This application is intended for educational and simulation purposes only. Its results are not validated clinical predictions or medical dosing recommendations.

---

## Key Features

### 1. Patient and Drug Configuration
- Configure patient weight and individual variability parameters.
- Define drug bioavailability, clearance, volume of distribution and absorption rate.
- Configure compartment transfer rates and therapeutic concentration ranges.
- Set pharmacodynamic parameters.

### 2. Dosing Management
- Single-dose administration.
- Repeated dosing schedules.
- Loading and maintenance dose regimens.
- Intravenous bolus administration.
- Intravenous infusion.
- Oral administration.
- Custom editable dosing schedules.
- Support for mixed administration routes where permitted by the selected model.

### 3. Pharmacokinetic Simulation
- One-compartment model.
- Two-compartment model.
- Oral two-compartment model.
- Simulation using multiple numerical integration methods.
- Concentration-time data generation.
- Compartment amount tracking.

### 4. Pharmacodynamic Simulation
- Linear pharmacodynamic response.
- Sigmoid Emax response.
- Optional effect-site concentration modelling.
- Simulation of drug effects alongside concentration profiles.

### 5. Dose Calculation and Analysis
- Target-based loading and maintenance dose calculations.
- Suitable-dose search within supported configurations.
- Maximum concentration (Cmax).
- Time to maximum concentration (Tmax).
- Area under the concentration-time curve (AUC).
- Terminal half-life estimation.
- Drug accumulation analysis.
- Therapeutic-window duration.
- Steady-state average concentration where applicable.

### 6. Virtual Patient Population
- Generate multiple virtual patients.
- Configure population size and weight distribution.
- Introduce individual variability in clearance and volume of distribution.
- Use reproducible random seeds.
- Simulate drug responses across the generated population.
- Compare individual patient results and population-level statistics.

### 7. Data Management
- Save and load simulation configurations.
- Export individual simulation results to CSV.
- Export population results to CSV.
- Generate plain-text simulation reports.

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java Swing | Graphical user interface |
| AWT | GUI components and custom graphics |
| Object-Oriented Programming | Application architecture and modularity |
| Numerical Methods | Solving pharmacokinetic differential equations |
| CSV / Properties | Data storage and export |
| Git & GitHub | Version control and collaboration |
| Eclipse IDE | Development environment |

The application uses standard Java libraries and does not require external GUI or testing dependencies.

---

## System Architecture

The application follows a modular architecture that separates mathematical computation, pharmacological modelling, user interaction and data management.

The major components include:

**1. Simulation Engine**
- Compartment model implementations.
- Differential equation calculations.
- Numerical integration algorithms.
- Dosing and simulation time management.

**2. Models and Patient Configuration**
- Drug and patient representations.
- Patient-specific pharmacokinetic parameters.
- Virtual patient generation.
- Pharmacodynamic response models.

**3. Analysis**
- Pharmacokinetic metric calculations.
- Therapeutic-window analysis.
- Dose calculations and suitable-dose search.
- Population-level statistical analysis.

**4. Graphical User Interface**
- Patient and drug configuration.
- Dosing controls.
- Simulation settings.
- Individual and population result presentation.
- Graphical concentration visualisation.

**5. Data Management**
- Configuration persistence.
- CSV exports.
- Text reports.

The components communicate through defined interfaces and data structures to keep the application modular and maintainable.

---

## Team Responsibilities

The project was developed collaboratively by three team members, with each member responsible for a major part of the application.

### Awais Ahmed Kamil — Mathematical Simulation Engine

**Primary responsibility:** Development of the mathematical and numerical engine responsible for simulating drug movement through the body.

Main contributions:

- Implementation of one-compartment, two-compartment and oral two-compartment models.
- Development of differential equations governing drug movement.
- Implementation of Euler, RK4 and adaptive RK45 numerical solvers.
- Intravenous bolus, intravenous infusion and oral administration support.
- Single and repeated dosing schedules.
- Loading and maintenance dosing integration.
- Simulation execution and time-series generation.
- Compartment amount and concentration calculations.
- Numerical validation and testing.

### Sarim Ahmed — Patient and Pharmacological Modelling

**Primary responsibility:** Development of patient-specific drug modelling, pharmacodynamics and population-level analysis.

Main contributions:

- Drug and patient model implementation.
- Weight-based clearance and volume calculations.
- Virtual patient population generation.
- Patient variability and reproducible random generation.
- Linear and sigmoid Emax pharmacodynamic models.
- Effect-site concentration modelling.
- Pharmacokinetic metric calculations.
- Therapeutic-window analysis.
- Loading-dose and maintenance-dose calculations.
- Suitable-dose search and population analysis.

### Muhammad Mustafa — GUI and Application Integration

**Primary responsibility:** Development of the graphical interface and integration of the backend components into a usable desktop application.

Main contributions:

- Java Swing application interface.
- Patient and drug configuration screens.
- Dosing and simulation control panels.
- Results presentation and concentration plotting.
- Virtual population interface.
- Input validation and user interaction.
- Configuration saving and loading.
- CSV and text report exports.
- Integration of simulation and pharmacological modules.
- Background execution and progress handling.

### Shared Responsibilities

All team members contributed to:

- Overall project planning and architecture.
- Defining interfaces and communication between modules.
- Integration testing and debugging.
- Version control and GitHub collaboration.
- Requirement verification.
- Project documentation and presentation.

---

## Pharmacokinetic Models

The simulator supports three compartment-based pharmacokinetic models.

| Model | Description |
|---|---|
| One-Compartment | Represents the body as a single compartment in which the drug is distributed and eliminated. |
| Two-Compartment | Represents the body using central and peripheral compartments, allowing drug transfer between them. |
| Oral Two-Compartment | Adds a gastrointestinal absorption compartment alongside central and peripheral compartments. |

These models allow users to explore different drug administration and distribution behaviours.

## Numerical Methods

Pharmacokinetic models are represented using differential equations that require numerical integration to estimate drug concentrations over time.

The application implements three numerical methods:

- **Euler Method:** A basic numerical integration technique using the derivative at the beginning of each step.
- **Fourth-Order Runge-Kutta (RK4):** A more accurate fixed-step integration method using multiple derivative evaluations per step.
- **Adaptive Runge-Kutta (RK45):** An adaptive integration method that adjusts step size according to an error tolerance.

Users can configure simulation parameters, including step size and adaptive solver settings.

---

## Virtual Patient Population

An important feature of the simulator is its ability to model variability between individuals.

Instead of simulating only one patient, the application can generate a population of virtual patients with varying characteristics.

Population generation supports:

- Configurable population size.
- Mean and standard deviation of patient weight.
- Independent variability in clearance and volume of distribution.
- Seeded random generation for reproducibility.
- Individual patient simulations using common drug and regimen settings.

Results include individual patient metrics, concentration samples, population averages and therapeutic-window percentages.

---

## Installation and Execution

### Requirements

- Java Development Kit (JDK) 8 or newer.
- Git (if cloning the repository).
- A graphical desktop environment for running the Swing application.

### 1. Clone the Repository

```bash
git clone https://github.com/awaiskamil-dev/virtual-patient-simulator.git
```

### 2. Navigate to the Project Directory

```bash
cd virtual-patient-simulator
```

### 3. Build the Application

On Linux/macOS:

```bash
./build.sh
```

### 4. Run the Application

```bash
./run.sh
```

### 5. Run Tests

```bash
./test.sh
```

### Running Through Eclipse

1. Open Eclipse.
2. Select **File → Import → General → Existing Projects into Workspace**.
3. Select the cloned repository directory.
4. Configure a compatible JDK under Java Build Path.
5. Locate `src/gui/MainWindow.java`.
6. Run it using **Run As → Java Application**.

The project also includes Eclipse configuration files for importing it directly into the workspace.

---

## Testing

The project includes standalone Java test programs covering the mathematical backend and integrated application functionality.

Testing covers:

- Compartment model calculations.
- Numerical solver behaviour.
- Drug administration routes.
- Dosing schedules and dose calculations.
- Pharmacodynamic integration.
- Patient-specific modelling.
- Virtual population generation and simulations.
- GUI configuration and interaction.
- Input validation.
- File saving, loading and exporting.
- Integration between application components.

The documented test suite contains 35 passing test programs.

Run the complete test suite using:

```bash
./test.sh
```

---

## Screenshots

Screenshots of the application's graphical interface and simulation results will be added here.

### Main Application

![Main Application](docs/screenshots/main-window.png)

### Dosing Configuration

![Dosing Configuration](docs/screenshots/dosing.png)

### Model Configuration

![Model Configuration](docs/screenshots/model.png)

### Simulation Results

![Simulation Results](docs/screenshots/simulation-results.png)

### Virtual Patient Population

![Virtual Patient Population](docs/screenshots/population.png)

---

## Limitations

- Default patient and drug values are illustrative rather than clinically fitted.
- Suitable-dose search supports only specific model and administration combinations.
- Some pharmacokinetic metrics are estimates dependent on simulation sampling.
- Population simulations use bounded parameter distributions.
- The application is not intended for clinical decision-making.

---

## Future Improvements

Potential future enhancements include:

- Additional pharmacokinetic compartment models.
- More advanced population variability distributions.
- Expanded dose optimisation capabilities.
- Additional pharmacodynamic response models.
- Improved data visualisation and reporting.
- More comprehensive simulation validation.
- Enhanced user interface and usability.

---

## Repository

**GitHub:** https://github.com/awaiskamil-dev/virtual-patient-simulator

**Project:** Virtual Patient Simulator

**Language:** Java

**Application Type:** Desktop Application

**Team Size:** 3 Members

**Project Domain:** Pharmacokinetics and Pharmacodynamics

---

*Developed as a university Object-Oriented Programming project.*