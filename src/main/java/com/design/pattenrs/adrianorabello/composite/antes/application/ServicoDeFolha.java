package com.design.pattenrs.adrianorabello.composite.antes.application;

import com.design.pattenrs.adrianorabello.composite.antes.domain.Departamento;
import com.design.pattenrs.adrianorabello.composite.antes.domain.Funcionario;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Versão "sem padrão": o serviço conhece a estrutura interna do departamento
 * e repete o mesmo esqueleto (loop de funcionários + loop recursivo de subdepartamentos) em cada operação.
 */
public class ServicoDeFolha {

    public BigDecimal custoMensal(Departamento departamento) {
        BigDecimal total = BigDecimal.ZERO;
        for (Funcionario funcionario : departamento.getFuncionarios()) {      // loop 1: folhas
            total = total.add(funcionario.salario());
        }
        for (Departamento sub : departamento.getSubdepartamentos()) {         // loop 2: galhos (recursão)
            total = total.add(custoMensal(sub));
        }
        return total;
    }

    // DOR: mesmo esqueleto copiado...
    public int quantidadeDePessoas(Departamento departamento) {
        int total = departamento.getFuncionarios().size();
        for (Departamento sub : departamento.getSubdepartamentos()) {
            total += quantidadeDePessoas(sub);
        }
        return total;
    }

    // DOR: ...e copiado de novo.
    public String organograma(Departamento departamento) {
        List<String> linhas = new ArrayList<>();
        desenhar(departamento, 0, linhas);
        return String.join("\n", linhas);
    }

    private void desenhar(Departamento departamento, int nivel, List<String> linhas) {
        String recuo = "  ".repeat(nivel);
        linhas.add(recuo + departamento.getNome() + " (R$ " + custoMensal(departamento).toPlainString() + ")");
        for (Funcionario funcionario : departamento.getFuncionarios()) {
            linhas.add("  ".repeat(nivel + 1) + funcionario.nome() + " - " + funcionario.cargo()
                    + " (R$ " + funcionario.salario().toPlainString() + ")");
        }
        for (Departamento sub : departamento.getSubdepartamentos()) {
            desenhar(sub, nivel + 1, linhas);
        }
    }
}
