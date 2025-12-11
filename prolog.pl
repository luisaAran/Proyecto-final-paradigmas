
:- dynamic enfermedad/5.

% diagnostico: Devuelve una enfermedad que coincide con al menos un síntoma.
diagnostico(SintsBuscados, Nom, Id, Cat, Recs) :-
	enfermedad(Id, Nom, Sints, Cat, Recs),
	member(S, SintsBuscados),
	member(S, Sints).

% diagnostico_categoria: Devuelve enfermedades de una categoría específica.
diagnostico_categoria(CatBuscada, Nom, Id, Cat, Recs) :-
	enfermedad(Id, Nom, _, Cat, Recs),
	CatBuscada = Cat.

% recomendacion: Devuelve Id y la lista de recomendaciones de la enfermedad, buscando por nombre normalizado.
recomendacion(Nom, Id, Recs) :-
	enfermedad(Id, Nom, _, _, Recs).

% enfermedades_cronicas: Devuelve Id, nombre, síntomas, categoría y recomendaciones para enfermedades crónicas.
enfermedades_cronicas(Nom, Id, Sints, Cat, Recs) :-
	enfermedad(Id, Nom, Sints, Cat, Recs),
	Cat = cronica.

% enfermedades_por_sintoma: Devuelve todas las enfermedades que presentan un síntoma específico.
enfermedades_por_sintoma(Sint, Nom, Id, Cat, Recs) :-
	enfermedad(Id, Nom, Sints, Cat, Recs),
	member(Sint, Sints).
