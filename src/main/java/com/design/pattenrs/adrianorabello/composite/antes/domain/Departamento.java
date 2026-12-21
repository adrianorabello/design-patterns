package com.design.pattenrs.adrianorabello.composite.antes.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * DOR: duas listas, uma para cada "tipo" de membro.
 * Um terceiro tipo (prestador PJ) exige uma terceira lista e mudanças em todo o código que percorre a árvore.
 */
public class Departamento {

    private final String nome;
    private final List<Funcionario> funcionarios = new ArrayList<>();
    private final List<Departamento> subdepartamentos = new ArrayList<>();

    public Departamento(String nome) {
        this.nome = nome;
    }

    public Departamento adicionarFuncionario(Funcionario funcionario) {
        funcionarios.add(funcionario);
        return this;
    }

    public Departamento adicionarSubdepartamento(Departamento departamento) {
        if (departamento == this) {
            throw new IllegalArgumentException("Departamento não pode conter a si mesmo");
        }
        subdepartamentos.add(departamento);
        return this;
    }

    public String getNome() { return nome; }
    public List<Funcionario> getFuncionarios() { return funcionarios; }
    public List<Departamento> getSubdepartamentos() { return subdepartamentos; }
}
