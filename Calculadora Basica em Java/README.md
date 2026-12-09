# Calculadora em Java

Calculadora de console com operações inteiras, fatorial, soma de intervalos e histórico da sessão. A classe `Calculos` concentra as regras, enquanto `Calculadora` processa entradas e apresenta os resultados.

```powershell
javac -encoding UTF-8 Calculadora.java Calculos.java CalculosTest.java
java CalculosTest
java Calculadora
```

Digite `1 2 3` para calcular 2 + 3. Em seguida, `3 ultimo 4` reaproveita 5 e produz 20. A opção `0` exibe o histórico. `sair` encerra a sessão.

A divisão inteira trunca em direção a zero. A soma inclui os dois extremos e aceita ordem invertida. Operações e soma devem caber em `int`. O fatorial aceita de 0 a 20 e retorna `long`. Uma falha mostra o erro e preserva o último resultado válido. Caso esse resultado não caiba em `int`, a interface pede outro operando.

[Simular as operações no navegador](https://broken157.github.io/demonstracoes-projetos/calculadora-java/).
