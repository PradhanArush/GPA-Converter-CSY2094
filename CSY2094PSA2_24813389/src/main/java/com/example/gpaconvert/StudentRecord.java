package com.example.gpaconvert;

import javafx.beans.property.*;

public class StudentRecord {
    private final IntegerProperty id;
    private final StringProperty studentName;
    private final StringProperty address;
    private final StringProperty term;
    private final StringProperty subject1;
    private final StringProperty subject2;
    private final StringProperty subject3;
    private final StringProperty subject4;
    private final StringProperty subject5;
    private final StringProperty subject6;
    private final StringProperty subject7;
    private final StringProperty subject8;
    private final DoubleProperty gpa;

    public StudentRecord(int id, String studentName, String address, String term,
                         String subject1, String subject2, String subject3,
                         String subject4, String subject5, String subject6,
                         String subject7, String subject8, double gpa) {
        this.id = new SimpleIntegerProperty(id);
        this.studentName = new SimpleStringProperty(studentName);
        this.address = new SimpleStringProperty(address);
        this.term = new SimpleStringProperty(term);
        this.subject1 = new SimpleStringProperty(subject1);
        this.subject2 = new SimpleStringProperty(subject2);
        this.subject3 = new SimpleStringProperty(subject3);
        this.subject4 = new SimpleStringProperty(subject4);
        this.subject5 = new SimpleStringProperty(subject5);
        this.subject6 = new SimpleStringProperty(subject6);
        this.subject7 = new SimpleStringProperty(subject7);
        this.subject8 = new SimpleStringProperty(subject8);
        this.gpa = new SimpleDoubleProperty(gpa);
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getStudentName() { return studentName.get(); }
    public void setStudentName(String studentName) { this.studentName.set(studentName); }
    public StringProperty studentNameProperty() { return studentName; }

    public String getAddress() { return address.get(); }
    public void setAddress(String address) { this.address.set(address); }
    public StringProperty addressProperty() { return address; }

    public String getTerm() { return term.get(); }
    public void setTerm(String term) { this.term.set(term); }
    public StringProperty termProperty() { return term; }

    public String getSubject1() { return subject1.get(); }
    public void setSubject1(String subject1) { this.subject1.set(subject1); }
    public StringProperty subject1Property() { return subject1; }

    public String getSubject2() { return subject2.get(); }
    public void setSubject2(String subject2) { this.subject2.set(subject2); }
    public StringProperty subject2Property() { return subject2; }

    public String getSubject3() { return subject3.get(); }
    public void setSubject3(String subject3) { this.subject3.set(subject3); }
    public StringProperty subject3Property() { return subject3; }

    public String getSubject4() { return subject4.get(); }
    public void setSubject4(String subject4) { this.subject4.set(subject4); }
    public StringProperty subject4Property() { return subject4; }

    public String getSubject5() { return subject5.get(); }
    public void setSubject5(String subject5) { this.subject5.set(subject5); }
    public StringProperty subject5Property() { return subject5; }

    public String getSubject6() { return subject6.get(); }
    public void setSubject6(String subject6) { this.subject6.set(subject6); }
    public StringProperty subject6Property() { return subject6; }

    public String getSubject7() { return subject7.get(); }
    public void setSubject7(String subject7) { this.subject7.set(subject7); }
    public StringProperty subject7Property() { return subject7; }

    public String getSubject8() { return subject8.get(); }
    public void setSubject8(String subject8) { this.subject8.set(subject8); }
    public StringProperty subject8Property() { return subject8; }

    public double getGpa() { return gpa.get(); }
    public void setGpa(double gpa) { this.gpa.set(gpa); }
    public DoubleProperty gpaProperty() { return gpa; }
}