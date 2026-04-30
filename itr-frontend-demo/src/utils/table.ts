export type TableColumnDisplayType = 'text' | 'number' | 'fixed' | 'action';

type TableColumnAlign = 'left' | 'right' | 'center';

const alignMap: Record<TableColumnDisplayType, TableColumnAlign> = {
  text: 'left',
  number: 'right',
  fixed: 'center',
  action: 'center'
};

function buildColumnClass(prefix: 'cell' | 'header', type: TableColumnDisplayType) {
  return `typed-table-${prefix} typed-table-${prefix}--${type}`;
}

export function getTableColumnProps(type: TableColumnDisplayType) {
  return {
    align: alignMap[type],
    customCell: () => ({
      class: buildColumnClass('cell', type)
    }),
    customHeaderCell: () => ({
      class: buildColumnClass('header', type)
    })
  };
}

export function getSampleColumnDisplayType(fieldType?: string): TableColumnDisplayType {
  const normalized = (fieldType ?? '').toLowerCase();

  if (
    ['int', 'integer', 'long', 'float', 'double', 'decimal', 'number', 'amount', 'count', 'rate', 'ratio'].some(
      (keyword) => normalized.includes(keyword)
    )
  ) {
    return 'number';
  }

  if (['bool', 'boolean', 'enum', 'status', 'type', 'flag', 'level'].some((keyword) => normalized.includes(keyword))) {
    return 'fixed';
  }

  return 'text';
}

export function getTableTextAlign(type: TableColumnDisplayType): TableColumnAlign {
  return alignMap[type];
}
