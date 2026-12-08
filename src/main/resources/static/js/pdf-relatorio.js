import '../vendor/pdf/jspdf.umd.min.js';
import { autoTable } from '../vendor/pdf/autotable.js';
import { dataBR, rotulos } from './api.js';

async function fonte(arquivo) {
  const res = await fetch('/vendor/pdf/' + arquivo);
  if (!res.ok) throw new Error('Não foi possível carregar a fonte do relatório.');
  const dados = new Uint8Array(await res.arrayBuffer());
  const partes = [];
  for (let inicio = 0; inicio < dados.length; inicio += 16384) {
    partes.push(String.fromCharCode(...dados.subarray(inicio, inicio + 16384)));
  }
  return btoa(partes.join(''));
}

export async function baixarRelatorio(ocorrencias, agentes) {
  const { jsPDF } = window.jspdf;
  const doc = new jsPDF({ unit: 'mm', format: 'a4', compress: true, putOnlyUsedFonts: true });
  const [regular, negrito] = await Promise.all([fonte('DejaVuSans.ttf'), fonte('DejaVuSans-Bold.ttf')]);
  doc.addFileToVFS('Regular.ttf', regular);
  doc.addFileToVFS('Negrito.ttf', negrito);
  doc.addFont('Regular.ttf', 'DejaVu', 'normal');
  doc.addFont('Negrito.ttf', 'DejaVu', 'bold');
  doc.setProperties({ title: 'Relatório de atendimentos · Ronda Maria da Penha', author: 'Projeto PPA · IFBA' });

  function titulo(frase, y, tamanho) {
    doc.setTextColor(51, 40, 57).setFont('DejaVu', 'bold').setFontSize(tamanho).text(frase, 16, y);
  }
  const estilo = {
    margin: { left: 16, right: 16, top: 26, bottom: 22 },
    theme: 'striped',
    styles: { font: 'DejaVu', fontSize: 8.2, cellPadding: 2.5, overflow: 'linebreak' },
    headStyles: { fillColor: [98, 66, 117], textColor: 255, fontStyle: 'bold' },
    alternateRowStyles: { fillColor: [247, 245, 248] },
    showHead: 'everyPage', rowPageBreak: 'avoid',
  };

  titulo('Relatório de atendimentos', 34, 19);
  doc.setFont('DejaVu', 'normal').setFontSize(10)
    .text('Período de ' + dataBR(ocorrencias.inicio) + ' a ' + dataBR(ocorrencias.fim), 16, 43);
  titulo('Ocorrências por tipo', 58, 12);
  autoTable(doc, { ...estilo, startY: 62, head: [['Tipo de ocorrência', 'Quantidade']],
    body: Object.entries(ocorrencias.porTipo).map(([tipo, qtd]) => [rotulos[tipo] || tipo, qtd]),
    foot: [['Total de ocorrências', ocorrencias.totalOcorrencias]],
    footStyles: { fillColor: [238, 232, 241], textColor: [51, 40, 57] },
  });
  let y = doc.lastAutoTable.finalY + 13;
  if (y > 245) { doc.addPage(); y = 32; }
  titulo('Atividade por agente', y, 12);
  if (agentes.length) {
    autoTable(doc, { ...estilo, startY: y + 4,
      head: [['Agente / matrícula', 'Rondas', 'Concluídas', 'Preventivas', 'Ocorrências']],
      body: agentes.map(a => [a.nome + '\n' + a.matricula, a.totalRondas, a.rondasConcluidas,
        a.visitasPreventivas, a.ocorrenciasRegistradas]),
      columnStyles: { 0: { cellWidth: 64 } },
    });
  } else {
    doc.setFont('DejaVu', 'normal').setFontSize(9).text('Nenhum agente cadastrado.', 16, y + 8);
  }
  const paginas = doc.getNumberOfPages();
  for (let i = 1; i <= paginas; i++) {
    doc.setPage(i);
    doc.setFont('DejaVu', 'bold').setFontSize(9).setTextColor(98, 66, 117)
      .text('RONDA MARIA DA PENHA', 16, 14);
    doc.setDrawColor(216, 208, 220).line(16, 19, 194, 19).line(16, 279, 194, 279);
    doc.setFont('DejaVu', 'normal').setFontSize(8).setTextColor(87, 82, 90)
      .text('IFBA · Projeto PPA', 16, 286).text('Página ' + i + ' de ' + paginas, 194, 286, { align: 'right' });
  }
  doc.save('Relatorio_Ronda_' + ocorrencias.inicio + '_a_' + ocorrencias.fim + '.pdf');
}
