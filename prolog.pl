
:- dynamic enfermedad/5.

diagnostico(SintsBuscados, Nom, Id, Cat, Recs) :-
	enfermedad(Id, Nom, Sints, Cat, Recs),
	member(S, SintsBuscados),
	member(S, Sints).

diagnostico_categoria(CatBuscada, Nom, Id, Cat, Recs) :-
	enfermedad(Id, Nom, _, Cat, Recs),
	CatBuscada = Cat.

recomendacion(Nom, Id, Recs) :-
	enfermedad(Id, Nom, _, _, Recs).

enfermedades_cronicas(Nom, Id, Sints, Cat, Recs) :-
	enfermedad(Id, Nom, Sints, Cat, Recs),
	Cat = cronica.

enfermedades_por_sintoma(Sint, Nom, Id, Cat, Recs) :-
	enfermedad(Id, Nom, Sints, Cat, Recs),
	member(Sint, Sints).
